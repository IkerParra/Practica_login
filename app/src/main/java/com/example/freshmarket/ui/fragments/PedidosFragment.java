package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.R;
import com.example.freshmarket.model.Pedido;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.network.HistorialResponse;
import com.example.freshmarket.ui.adapters.LineaPedidoAdapter;
import com.example.freshmarket.ui.adapters.PedidoAdapter;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoListener {

    private RecyclerView rvPedidos;
    private ProgressBar progressBar;
    private View layoutError;
    private TextView tvError, tvVacio;

    private PedidoAdapter adapter;
    private Call<HistorialResponse> llamadaActual;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPedidos = view.findViewById(R.id.rvPedidos);
        progressBar = view.findViewById(R.id.progressBar);
        layoutError = view.findViewById(R.id.layoutError);
        tvError = view.findViewById(R.id.tvError);
        tvVacio = view.findViewById(R.id.tvVacio);

        adapter = new PedidoAdapter(this);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);

        view.findViewById(R.id.btnReintentar).setOnClickListener(v -> cargarHistorial());

        cargarHistorial();
    }

    // ---------------- Carga desde la API (GET historial_pedidos.php) ----------------

    private void cargarHistorial() {
        mostrarCargando();
        llamadaActual = ApiClient.getService().getHistorial();
        llamadaActual.enqueue(new Callback<HistorialResponse>() {
            @Override
            public void onResponse(@NonNull Call<HistorialResponse> call,
                                   @NonNull Response<HistorialResponse> response) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                HistorialResponse body = response.body();
                if (response.isSuccessful() && body != null
                        && "ok".equals(body.getEstado()) && body.getPedidos() != null) {
                    adapter.setPedidos(body.getPedidos());
                    layoutError.setVisibility(View.GONE);
                    rvPedidos.setVisibility(View.VISIBLE);
                    tvVacio.setVisibility(body.getPedidos().isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    mostrarError(body != null && body.getMensaje() != null
                            ? body.getMensaje() : getString(R.string.error_respuesta_servidor));
                }
            }

            @Override
            public void onFailure(@NonNull Call<HistorialResponse> call, @NonNull Throwable t) {
                if (!isAdded() || call.isCanceled()) return;
                progressBar.setVisibility(View.GONE);
                mostrarError(getString(R.string.error_conexion_historial));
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
        rvPedidos.setVisibility(View.GONE);
        tvVacio.setVisibility(View.GONE);
    }

    // ---------------- Detalle de un pedido ----------------

    @Override
    public void onPedidoClick(Pedido pedido) {
        View vista = getLayoutInflater().inflate(R.layout.bottom_sheet_detalle_pedido, null);

        ((TextView) vista.findViewById(R.id.tvTituloDetalle))
                .setText(getString(R.string.pedido_numero, pedido.getId()));
        ((TextView) vista.findViewById(R.id.tvFechaDetalle)).setText(pedido.getFechaFormateada());
        ((TextView) vista.findViewById(R.id.tvClienteDetalle))
                .setText(getString(R.string.cliente_pedido, pedido.getNombreCliente()));
        ((TextView) vista.findViewById(R.id.tvDireccionDetalle))
                .setText(getString(R.string.direccion_pedido, pedido.getDireccion()));
        ((TextView) vista.findViewById(R.id.tvBase)).setText(formatoMoneda.format(pedido.getBaseImponible()));
        ((TextView) vista.findViewById(R.id.tvIva)).setText(formatoMoneda.format(pedido.getIva()));
        ((TextView) vista.findViewById(R.id.tvTotal)).setText(formatoMoneda.format(pedido.getTotal()));

        RecyclerView rvLineas = vista.findViewById(R.id.rvLineas);
        rvLineas.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLineas.setAdapter(new LineaPedidoAdapter(pedido.getLineas()));

        BottomSheetDialog hoja = new BottomSheetDialog(requireContext());
        hoja.setContentView(vista);
        hoja.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        hoja.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (llamadaActual != null) llamadaActual.cancel();
    }
}
