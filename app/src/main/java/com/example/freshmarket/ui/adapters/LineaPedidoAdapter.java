package com.example.freshmarket.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.freshmarket.R;
import com.example.freshmarket.model.LineaPedido;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Productos comprados en un pedido (detalle del historial). Solo lectura. */
public class LineaPedidoAdapter extends RecyclerView.Adapter<LineaPedidoAdapter.LineaViewHolder> {

    private final List<LineaPedido> lineas;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    public LineaPedidoAdapter(List<LineaPedido> lineas) {
        this.lineas = lineas;
    }

    @NonNull
    @Override
    public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_linea_pedido, parent, false);
        return new LineaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LineaViewHolder h, int position) {
        LineaPedido l = lineas.get(position);
        h.tvNombre.setText(l.getNombre());
        h.tvDetalle.setText(h.itemView.getContext().getString(R.string.linea_cantidad_precio,
                l.getCantidad(), formatoMoneda.format(l.getPrecioUnitario())));
        h.tvSubtotal.setText(formatoMoneda.format(l.getSubtotal()));

        Glide.with(h.itemView)
                .load(l.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(h.ivImagen);
    }

    @Override
    public int getItemCount() {
        return lineas.size();
    }

    static class LineaViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImagen;
        final TextView tvNombre, tvDetalle, tvSubtotal;

        LineaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivImagen);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
        }
    }
}
