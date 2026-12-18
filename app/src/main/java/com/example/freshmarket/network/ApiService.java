package com.example.freshmarket.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    // Los parámetros null no se envían en la URL
    @GET("productos.php")
    Call<ProductosResponse> getProductos(@Query("categoria") String categoria,
                                         @Query("q") String busqueda);

    // Persona 2 añadirá aquí crear_pedido.php (POST) e historial_pedidos.php (GET)
}
