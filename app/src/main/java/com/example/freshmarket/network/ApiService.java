package com.example.freshmarket.network;

import com.example.freshmarket.model.PedidoRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // Los parámetros null no se envían en la URL
    @GET("productos.php")
    Call<ProductosResponse> getProductos(@Query("categoria") String categoria,
                                         @Query("q") String busqueda);

    // Registra el pedido en MySQL, guarda sus líneas y descuenta el stock
    @POST("crear_pedido.php")
    Call<PedidoResponse> crearPedido(@Body PedidoRequest pedido);

    @GET("historial_pedidos.php")
    Call<HistorialResponse> getHistorial();
}
