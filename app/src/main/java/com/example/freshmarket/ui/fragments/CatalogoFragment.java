package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.MainActivity;
import com.example.freshmarket.R;
import com.example.freshmarket.database.FreshMarketDbHelper;
import com.example.freshmarket.model.ItemCarrito;
import com.example.freshmarket.model.Producto;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.network.ProductosResponse;
import com.example.freshmarket.ui.adapters.ProductoAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment implements ProductoAdapter.OnProductoListener {

    private RecyclerView rvProductos;
    private ProgressBar progressBar;
    private View layoutError;
    private TextView tvError, tvVacio;
    private SearchView searchView;
    private Spinner spinnerCategoria;
    private Chip chipFavoritos;

    private ProductoAdapter adapter;
    private FreshMarketDbHelper dbHelper;
    private Call<ProductosResponse> llamadaActual;

    private final List<Producto> todos = new ArrayList<>();
    private String textoBusqueda = "";
    private String categoriaSeleccionada = null; // null = todas
    private Set<Integer> favoritos = new HashSet<>(); // ids guardados en favoritos_local
    private boolean soloFavoritos = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvProductos = view.findViewById(R.id.rvProductos);
        progressBar = view.findViewById(R.id.progressBar);
        layoutError = view.findViewById(R.id.layoutError);
        tvError = view.findViewById(R.id.tvError);
        tvVacio = view.findViewById(R.id.tvVacio);
        searchView = view.findViewById(R.id.searchView);
        spinnerCategoria = view.findViewById(R.id.spinnerCategoria);
        chipFavoritos = view.findViewById(R.id.chipFavoritos);

        dbHelper = new FreshMarketDbHelper(requireContext());

        adapter = new ProductoAdapter(this);
        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProductos.setAdapter(adapter);

        // Favoritos guardados en SQLite: se marcan los corazones y se pueden filtrar
        favoritos = dbHelper.obtenerFavoritos();
        adapter.setFavoritos(favoritos);
        chipFavoritos.setOnCheckedChangeListener((chip, marcado) -> {
            soloFavoritos = marcado;
            aplicarFiltros();
        });

        view.findViewById(R.id.btnReintentar).setOnClickListener(v -> cargarProductos());

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { return false; }
            @Override public boolean onQueryTextChange(String newText) {
                textoBusqueda = newText == null ? "" : newText;
                aplicarFiltros();
                return true;
            }
        });

        spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                categoriaSeleccionada = position == 0 ? null : (String) parent.getItemAtPosition(position);
                aplicarFiltros();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        cargarProductos();
    }

    // ---------------- Carga desde la API (GET productos.php) ----------------

    private void cargarProductos() {
        mostrarCargando();
        llamadaActual = ApiClient.getService().getProductos(null, null);
        llamadaActual.enqueue(new Callback<ProductosResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductosResponse> call,
                                   @NonNull Response<ProductosResponse> response) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                ProductosResponse body = response.body();
                if (response.isSuccessful() && body != null
                        && "ok".equals(body.getEstado()) && body.getProductos() != null) {
                    todos.clear();
                    todos.addAll(body.getProductos());
                    rellenarCategorias();
                    layoutError.setVisibility(View.GONE);
                    rvProductos.setVisibility(View.VISIBLE);
                    aplicarFiltros();
                } else {
                    mostrarError(getString(R.string.error_respuesta_servidor));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProductosResponse> call, @NonNull Throwable t) {
                // También cae aquí si el JSON es inválido (p. ej. un warning de PHP mezclado)
                if (!isAdded() || call.isCanceled()) return;
                progressBar.setVisibility(View.GONE);
                mostrarError(getString(R.string.error_conexion));
            }
        });
    }

    private void mostrarCargando() {
        progressBar.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvVacio.setVisibility(View.GONE);
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        layoutError.setVisibility(View.VISIBLE);
        rvProductos.setVisibility(View.GONE);
        tvVacio.setVisibility(View.GONE);
    }

    // ---------------- Filtros (buscador + categoría) ----------------

    private void rellenarCategorias() {
        Set<String> categorias = new LinkedHashSet<>();
        for (Producto p : todos) categorias.add(p.getCategoria());
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.todas_categorias));
        opciones.addAll(categorias);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, opciones);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(spinnerAdapter);
    }

    private void aplicarFiltros() {
        String q = textoBusqueda.trim().toLowerCase(Locale.getDefault());
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : todos) {
            boolean okNombre = q.isEmpty() || p.getNombre().toLowerCase(Locale.getDefault()).contains(q);
            boolean okCategoria = categoriaSeleccionada == null
                    || categoriaSeleccionada.equals(p.getCategoria());
            boolean okFavorito = !soloFavoritos || favoritos.contains(p.getId());
            if (okNombre && okCategoria && okFavorito) filtrados.add(p);
        }
        adapter.setProductos(filtrados);
        tvVacio.setVisibility(filtrados.isEmpty() && layoutError.getVisibility() != View.VISIBLE
                ? View.VISIBLE : View.GONE);
    }

    // ---------------- Eventos del adaptador ----------------

    @Override
    public void onAnadirClick(Producto p, int cantidad) {
        dbHelper.agregarOActualizar(
                new ItemCarrito(p.getId(), p.getNombre(), p.getPrecio(), cantidad, p.getImagenUrl()));
        ((MainActivity) requireActivity()).actualizarBadgeCarrito();
        Snackbar.make(requireView(),
                getString(R.string.anadido_carrito, cantidad, p.getNombre()),
                Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onFavoritoClick(Producto p, boolean esFavorito) {
        if (esFavorito) {
            dbHelper.agregarFavorito(p.getId());
            favoritos.add(p.getId());
        } else {
            dbHelper.eliminarFavorito(p.getId());
            favoritos.remove(p.getId());
            if (soloFavoritos) aplicarFiltros(); // desaparece de la lista filtrada
        }
        Snackbar.make(requireView(),
                getString(esFavorito ? R.string.favorito_anadido : R.string.favorito_quitado, p.getNombre()),
                Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (llamadaActual != null) llamadaActual.cancel();
    }
}
