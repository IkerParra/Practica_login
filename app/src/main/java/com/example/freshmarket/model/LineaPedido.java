package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

/** Producto comprado dentro de un pedido del historial (tabla lineas_pedido). */
public class LineaPedido {
    @SerializedName("producto_id")
    private int productoId;
    private String nombre;
    @SerializedName("imagen_url")
    private String imagenUrl;
    private int cantidad;
    @SerializedName("precio_unitario")
    private double precioUnitario;
    private double subtotal;

    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre != null ? nombre : ""; }
    public String getImagenUrl() { return imagenUrl; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
}
