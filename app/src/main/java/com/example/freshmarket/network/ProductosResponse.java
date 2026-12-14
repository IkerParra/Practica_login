package com.example.freshmarket.network;

import com.example.freshmarket.model.Producto;
import java.util.List;

/** Respuesta de GET productos.php: {"estado":"ok","productos":[...]} */
public class ProductosResponse {
    private String estado;
    private List<Producto> productos;

    public String getEstado() { return estado; }
    public List<Producto> getProductos() { return productos; }
}
