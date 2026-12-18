package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

public class Producto {
    private int id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int stock;
    @SerializedName("imagen_url")
    private String imagenUrl;

    public int getId() { return id; }
    public String getNombre() { return nombre != null ? nombre : ""; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria != null ? categoria : ""; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagenUrl() { return imagenUrl; }
}
