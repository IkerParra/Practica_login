package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.MainActivity;
import com.example.freshmarket.R;
import com.example.freshmarket.database.FreshMarketDbHelper;
import com.example.freshmarket.model.ItemCarrito;
import com.example.freshmarket.model.PedidoRequest;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.network.PedidoResponse;
import com.example.freshmarket.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoListener {

    private static final double IVA = 0.10;

    private RecyclerView rvCarrito;
    private TextView tvVacio, tvBase, tvIva, tvTotal;
    private View cardResumen, progresoPedido;
    private MaterialButton btnConfirmar;

    private CarritoAdapter adapter;
    private FreshMarketDbHelper dbHelper;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    private List<ItemCarrito> items = new ArrayList<>();
    private boolean enviando = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCarrito = view.findViewById(R.id.rvCarrito);
        tvVacio = view.findViewById(R.id.tvCarritoVacio);
        cardResumen = view.findViewById(R.id.cardResumen);
        tvBase = view.findViewById(R.id.tvBase);
        tvIva = view.findViewById(R.id.tvIva);
        tvTotal = view.findViewById(R.id.tvTotal);
        progresoPedido = view.findViewById(R.id.progresoPedido);
        btnConfirmar = view.findViewById(R.id.btnConfirmar);

        dbHelper = new FreshMarketDbHelper(requireContext());

        adapter = new CarritoAdapter(this);
        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCarrito.setAdapter(adapter);

        btnConfirmar.setOnClickListener(v -> mostrarDialogoConfirmar());

        cargarCarrito();
    }

    // ---------------- Carrito (SQLite) ----------------

    private void cargarCarrito() {
        items = dbHelper.obtenerCarrito();
        adapter.setItems(items);

        boolean vacio = items.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvCarrito.setVisibility(vacio ? View.GONE : View.VISIBLE);
        cardResumen.setVisibility(vacio ? View.GONE : View.VISIBLE);
        actualizarImportes();
    }

    /**
     * Los precios del catálogo llevan el IVA incluido (en el ejemplo del enunciado el total es la suma de las líneas):
     * total = suma de subtotales; base imponible = total / 1,10; IVA = total - base.
     */
    private void actualizarImportes() {
        double total = calcularTotal();
        double base = redondear(total / (1 + IVA));
        tvBase.setText(formatoMoneda.format(base));
        tvIva.setText(formatoMoneda.format(redondear(total - base)));
        tvTotal.setText(formatoMoneda.format(total));
    }

    private double calcularTotal() {
        double total = 0;
        for (ItemCarrito item : items) total += item.getSubtotal();
        return redondear(total);
    }

    /** Redondeo a céntimos, igual que hacen crear_pedido.php e historial_pedidos.php. */
    private static double redondear(double importe) {
        return Math.round(importe * 100) / 100.0;
    }

    private void avisarCambioCarrito() {
        FragmentActivity actividad = getActivity();
        if (actividad instanceof MainActivity) {
            ((MainActivity) actividad).actualizarBadgeCarrito();
        }
    }

    // ---------------- Eventos del adaptador ----------------

    @Override
    public void onCantidadCambiada(ItemCarrito item, int nuevaCantidad) {
        if (enviando) return;
        dbHelper.actualizarCantidad(item.getProductoId(), nuevaCantidad);
        cargarCarrito();
        avisarCambioCarrito();
    }

    @Override
    public void onEliminarClick(ItemCarrito item) {
        if (enviando) return;
        dbHelper.eliminarDelCarrito(item.getProductoId());
        cargarCarrito();
        avisarCambioCarrito();

        Snackbar.make(requireView(), getString(R.string.eliminado_carrito, item.getNombre()),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.deshacer, v -> {
                    dbHelper.agregarOActualizar(item); // vuelve con la cantidad que tenía
                    if (getView() != null) cargarCarrito();
                    avisarCambioCarrito();
                })
                .show();
    }

    // ---------------- Confirmar pedido (POST crear_pedido.php) ----------------

    private void mostrarDialogoConfirmar() {
        if (items.isEmpty() || enviando) return;

        View vista = getLayoutInflater().inflate(R.layout.dialog_confirmar_pedido, null);
        TextInputLayout tilNombre = vista.findViewById(R.id.tilNombre);
        TextInputLayout tilDireccion = vista.findViewById(R.id.tilDireccion);
        TextInputEditText etNombre = vista.findViewById(R.id.etNombre);
        TextInputEditText etDireccion = vista.findViewById(R.id.etDireccion);
        ((TextView) vista.findViewById(R.id.tvTotalDialogo))
                .setText(getString(R.string.total_dialogo, formatoMoneda.format(calcularTotal())));

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirmar_pedido)
                .setView(vista)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.confirmar, null) // el listener se pone al mostrarlo, para validar sin cerrar
                .create();

        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String nombre = texto(etNombre.getText());
            String direccion = texto(etDireccion.getText());
            tilNombre.setError(nombre.isEmpty() ? getString(R.string.campo_obligatorio) : null);
            tilDireccion.setError(direccion.isEmpty() ? getString(R.string.campo_obligatorio) : null);
            if (!nombre.isEmpty() && !direccion.isEmpty()) {
                dialogo.dismiss();
                enviarPedido(nombre, direccion);
            }
        }));
        dialogo.show();
    }

    private static String texto(@Nullable Editable e) {
        return e == null ? "" : e.toString().trim();
    }

    private void enviarPedido(String nombre, String direccion) {
        setEnviando(true);
        PedidoRequest pedido = new PedidoRequest(nombre, direccion, calcularTotal(), items);

        // No se cancela al salir de la pantalla: si el servidor registra el pedido,
        // hay que vaciar el carrito igualmente para no repetir la compra.
        ApiClient.getService().crearPedido(pedido).enqueue(new Callback<PedidoResponse>() {
            @Override
            public void onResponse(@NonNull Call<PedidoResponse> call,
                                   @NonNull Response<PedidoResponse> response) {
                PedidoResponse body = response.isSuccessful() ? response.body() : leerError(response);

                if (body != null && "ok".equals(body.getEstado())) {
                    dbHelper.vaciarCarrito();
                    avisarCambioCarrito();
                    if (getView() == null) return;
                    setEnviando(false);
                    cargarCarrito();
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.pedido_confirmado_titulo)
                            .setMessage(getString(R.string.pedido_confirmado_msg,
                                    body.getPedidoId(), formatoMoneda.format(body.getTotal())))
                            .setPositiveButton(R.string.aceptar, null)
                            .show();
                } else {
                    if (getView() == null) return;
                    setEnviando(false);
                    String mensaje = body != null && body.getMensaje() != null
                            ? body.getMensaje() : getString(R.string.error_pedido);
                    mostrarError(mensaje);
                }
            }

            @Override
            public void onFailure(@NonNull Call<PedidoResponse> call, @NonNull Throwable t) {
                // XAMPP apagado, sin red o JSON no válido: el carrito sigue en SQLite
                if (getView() == null) return;
                setEnviando(false);
                mostrarError(getString(R.string.error_conexion_pedido));
            }
        });
    }

    /** Con HTTP 4xx/5xx Retrofit deja body() a null: el JSON de error viene en errorBody(). */
    @Nullable
    private static PedidoResponse leerError(Response<?> response) {
        try (ResponseBody error = response.errorBody()) {
            return error == null ? null : new Gson().fromJson(error.charStream(), PedidoResponse.class);
        } catch (Exception e) {
            return null;
        }
    }

    private void setEnviando(boolean valor) {
        enviando = valor;
        progresoPedido.setVisibility(valor ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!valor);
    }

    private void mostrarError(String mensaje) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.error_pedido_titulo)
                .setMessage(mensaje)
                .setPositiveButton(R.string.aceptar, null)
                .show();
    }
}
