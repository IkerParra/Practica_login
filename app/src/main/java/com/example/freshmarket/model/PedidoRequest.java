package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuerpo JSON de POST crear_pedido.php:
 * {"nombre_cliente":"...","direccion":"...","lineas":[{"producto_id":1,"cantidad":2}]}
 * El precio no se envía: el servidor usa el de la base de datos.
 */
public class PedidoRequest {

    @SerializedName("nombre_cliente")
    private final String nombreCliente;
    private final String direccion;
    private final List<Linea> lineas = new ArrayList<>();

    public PedidoRequest(String nombreCliente, String direccion, List<ItemCarrito> carrito) {
        this.nombreCliente = nombreCliente;
        this.direccion = direccion;
        for (ItemCarrito item : carrito) {
            lineas.add(new Linea(item.getProductoId(), item.getCantidad()));
        }
    }

    public static class Linea {
        @SerializedName("producto_id")
        private final int productoId;
        private final int cantidad;

        Linea(int productoId, int cantidad) {
            this.productoId = productoId;
            this.cantidad = cantidad;
        }
    }
}
