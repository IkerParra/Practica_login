package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuerpo JSON de POST crear_pedido.php (formato del enunciado):
 * {"cliente_nombre":"...","direccion":"...","total":5.19,
 *  "lineas":[{"producto_id":1,"cantidad":2,"precio_unitario":1.15}]}
 * El servidor vuelve a calcular el total con los precios de la base de datos.
 */
public class PedidoRequest {

    @SerializedName("cliente_nombre")
    private final String clienteNombre;
    private final String direccion;
    private final double total;
    private final List<Linea> lineas = new ArrayList<>();

    public PedidoRequest(String clienteNombre, String direccion, double total, List<ItemCarrito> carrito) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        for (ItemCarrito item : carrito) {
            lineas.add(new Linea(item.getProductoId(), item.getCantidad(), item.getPrecio()));
        }
    }

    public static class Linea {
        @SerializedName("producto_id")
        private final int productoId;
        private final int cantidad;
        @SerializedName("precio_unitario")
        private final double precioUnitario;

        Linea(int productoId, int cantidad, double precioUnitario) {
            this.productoId = productoId;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }
    }
}
