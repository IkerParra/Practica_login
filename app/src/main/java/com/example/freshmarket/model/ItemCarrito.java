package com.example.freshmarket.model;

/** Línea del carrito guardada en SQLite (tabla carrito_local). Compartida con Persona 2. */
public class ItemCarrito {
    private int idLocal;
    private int productoId;
    private String nombre;
    private double precio;
    private int cantidad;
    private String imagenUrl;

    public ItemCarrito(int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
    }

    public int getIdLocal() { return idLocal; }
    public void setIdLocal(int idLocal) { this.idLocal = idLocal; }
    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public String getImagenUrl() { return imagenUrl; }
    public double getSubtotal() { return precio * cantidad; }
}
