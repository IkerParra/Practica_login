package com.example.freshmarket.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.freshmarket.R;
import com.example.freshmarket.model.ItemCarrito;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Líneas del carrito guardadas en SQLite (carrito_local). */
public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface OnCarritoListener {
        void onCantidadCambiada(ItemCarrito item, int nuevaCantidad);
        void onEliminarClick(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final OnCarritoListener listener;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    public CarritoAdapter(OnCarritoListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder h, int position) {
        ItemCarrito item = items.get(position);
        Context ctx = h.itemView.getContext();

        h.tvNombre.setText(item.getNombre());
        h.tvPrecioUnitario.setText(ctx.getString(R.string.precio_unidad, formatoMoneda.format(item.getPrecio())));
        h.tvCantidad.setText(String.valueOf(item.getCantidad()));
        h.tvSubtotal.setText(formatoMoneda.format(item.getSubtotal()));
        h.btnMenos.setEnabled(item.getCantidad() > 1); // para quitarlo del todo, la papelera

        Glide.with(h.itemView)
                .load(item.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(h.ivImagen);

        h.btnMas.setOnClickListener(v -> {
            ItemCarrito actual = itemEn(h);
            if (actual != null) listener.onCantidadCambiada(actual, actual.getCantidad() + 1);
        });

        h.btnMenos.setOnClickListener(v -> {
            ItemCarrito actual = itemEn(h);
            if (actual != null && actual.getCantidad() > 1) {
                listener.onCantidadCambiada(actual, actual.getCantidad() - 1);
            }
        });

        h.ivEliminar.setOnClickListener(v -> {
            ItemCarrito actual = itemEn(h);
            if (actual != null) listener.onEliminarClick(actual);
        });
    }

    private ItemCarrito itemEn(CarritoViewHolder h) {
        int pos = h.getBindingAdapterPosition();
        return pos == RecyclerView.NO_POSITION ? null : items.get(pos);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImagen, ivEliminar;
        final TextView tvNombre, tvPrecioUnitario, tvCantidad, tvSubtotal;
        final View btnMenos, btnMas;

        CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivImagen);
            ivEliminar = itemView.findViewById(R.id.ivEliminar);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPrecioUnitario = itemView.findViewById(R.id.tvPrecioUnitario);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            btnMas = itemView.findViewById(R.id.btnMas);
        }
    }
}
