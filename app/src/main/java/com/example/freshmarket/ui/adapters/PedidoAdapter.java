package com.example.freshmarket.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.R;
import com.example.freshmarket.model.Pedido;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Lista del historial de pedidos (GET historial_pedidos.php). */
public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    public interface OnPedidoListener {
        void onPedidoClick(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoListener listener;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    public PedidoAdapter(OnPedidoListener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevos) {
        pedidos.clear();
        pedidos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder h, int position) {
        Pedido p = pedidos.get(position);
        Context ctx = h.itemView.getContext();

        h.tvNumeroPedido.setText(ctx.getString(R.string.pedido_numero, p.getId()));
        h.tvFecha.setText(p.getFechaFormateada());
        h.tvCliente.setText(ctx.getString(R.string.cliente_pedido, p.getClienteNombre()));
        h.tvArticulos.setText(ctx.getResources().getQuantityString(
                R.plurals.num_articulos, p.getNumArticulos(), p.getNumArticulos()));
        h.tvTotal.setText(formatoMoneda.format(p.getTotal()));

        h.itemView.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onPedidoClick(pedidos.get(pos));
        });
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNumeroPedido, tvFecha, tvCliente, tvArticulos, tvTotal;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumeroPedido = itemView.findViewById(R.id.tvNumeroPedido);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvCliente = itemView.findViewById(R.id.tvCliente);
            tvArticulos = itemView.findViewById(R.id.tvArticulos);
            tvTotal = itemView.findViewById(R.id.tvTotal);
        }
    }
}
