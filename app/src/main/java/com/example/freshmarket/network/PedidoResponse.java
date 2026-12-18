package com.example.freshmarket.network;

import com.google.gson.annotations.SerializedName;

/** Respuesta de POST crear_pedido.php: {"estado":"ok","pedido_id":12,"total":7.15} o {"estado":"error","mensaje":"..."} */
public class PedidoResponse {
    private String estado;
    private String mensaje;
    @SerializedName("pedido_id")
    private int pedidoId;
    private double total;

    public String getEstado() { return estado; }
    public String getMensaje() { return mensaje; }
    public int getPedidoId() { return pedidoId; }
    public double getTotal() { return total; }
}
