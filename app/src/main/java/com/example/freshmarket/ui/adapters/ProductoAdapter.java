package com.example.freshmarket.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.freshmarket.R;
import com.example.freshmarket.model.Producto;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoListener {
        void onAnadirClick(Producto producto, int cantidad);
        void onFavoritoClick(Producto producto, boolean esFavorito);
    }

    private final List<Producto> productos = new ArrayList<>();
    // Cantidad elegida por producto (id -> cantidad). Evita que se reinicie al hacer scroll.
    private final Map<Integer, Integer> cantidades = new HashMap<>();
    private final Set<Integer> favoritos = new HashSet<>();
    private final OnProductoListener listener;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    public ProductoAdapter(OnProductoListener listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> nuevos) {
        productos.clear();
        productos.addAll(nuevos);
        notifyDataSetChanged();
    }

    /** Para la ampliación de favoritos (Persona 2 / opcional). */
    public void setFavoritos(Set<Integer> ids) {
        favoritos.clear();
        favoritos.addAll(ids);
        notifyDataSetChanged();
    }

    private int getCantidad(int productoId) {
        Integer c = cantidades.get(productoId);
        return c == null ? 1 : c;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder h, int position) {
        Producto p = productos.get(position);
        int cantidad = getCantidad(p.getId());
        android.content.Context ctx = h.itemView.getContext();

        h.tvNombre.setText(p.getNombre());
        h.tvCategoria.setText(p.getCategoria());
        h.tvPrecio.setText(formatoMoneda.format(p.getPrecio()));
        h.tvStock.setText(p.getStock() <= 5
                ? ctx.getString(R.string.ultimas_unidades, p.getStock())
                : ctx.getString(R.string.stock_disponible, p.getStock()));
        h.tvCantidad.setText(String.valueOf(cantidad));
        h.ivFavorito.setImageResource(favoritos.contains(p.getId())
                ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);

        Glide.with(h.itemView)
                .load(p.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(h.ivImagen);

        h.btnMas.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            int actual = getCantidad(p.getId());
            if (actual < p.getStock()) {
                cantidades.put(p.getId(), actual + 1);
                notifyItemChanged(pos);
            } else {
                Toast.makeText(ctx, R.string.stock_maximo, Toast.LENGTH_SHORT).show();
            }
        });

        h.btnMenos.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            int actual = getCantidad(p.getId());
            if (actual > 1) { // mínimo 1
                cantidades.put(p.getId(), actual - 1);
                notifyItemChanged(pos);
            }
        });

        h.btnAnadir.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            listener.onAnadirClick(p, getCantidad(p.getId()));
            cantidades.put(p.getId(), 1); // vuelve a 1 tras añadir
            notifyItemChanged(pos);
        });

        h.ivFavorito.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            boolean ahoraEsFavorito = !favoritos.contains(p.getId());
            if (ahoraEsFavorito) favoritos.add(p.getId()); else favoritos.remove(p.getId());
            notifyItemChanged(pos);
            listener.onFavoritoClick(p, ahoraEsFavorito);
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImagen, ivFavorito;
        final TextView tvNombre, tvCategoria, tvPrecio, tvStock, tvCantidad;
        final View btnMenos, btnMas, btnAnadir;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivImagen);
            ivFavorito = itemView.findViewById(R.id.ivFavorito);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCategoria = itemView.findViewById(R.id.tvCategoria);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            tvStock = itemView.findViewById(R.id.tvStock);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnAnadir = itemView.findViewById(R.id.btnAnadir);
        }
    }
}
