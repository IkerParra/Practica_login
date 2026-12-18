package com.example.freshmarket.network;

import com.example.freshmarket.model.Pedido;
import java.util.List;

/** Respuesta de GET historial_pedidos.php: {"estado":"ok","pedidos":[...]} */
public class HistorialResponse {
    private String estado;
    private String mensaje;
    private List<Pedido> pedidos;

    public String getEstado() { return estado; }
    public String getMensaje() { return mensaje; }
    public List<Pedido> getPedidos() { return pedidos; }
}
