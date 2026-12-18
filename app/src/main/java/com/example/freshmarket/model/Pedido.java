package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Pedido del historial (GET historial_pedidos.php), con sus líneas. */
public class Pedido {
    private int id;
    @SerializedName("fecha_pedido")
    private String fechaPedido; // "2026-12-18 15:30:00" (formato de MySQL)
    @SerializedName("cliente_nombre")
    private String clienteNombre;
    private String direccion;
    @SerializedName("num_articulos")
    private int numArticulos;
    @SerializedName("base_imponible")
    private double baseImponible;
    private double iva;
    private double total;
    private List<LineaPedido> lineas;

    public int getId() { return id; }
    public String getFechaPedido() { return fechaPedido != null ? fechaPedido : ""; }
    public String getClienteNombre() { return clienteNombre != null ? clienteNombre : ""; }
    public String getDireccion() { return direccion != null ? direccion : ""; }
    public int getNumArticulos() { return numArticulos; }
    public double getBaseImponible() { return baseImponible; }
    public double getIva() { return iva; }
    public double getTotal() { return total; }
    public List<LineaPedido> getLineas() { return lineas != null ? lineas : new ArrayList<>(); }

    /** "2026-12-18 15:30:00" -> "18/12/2026 15:30". Si no se puede leer, devuelve la fecha tal cual. */
    public String getFechaFormateada() {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(getFechaPedido());
            return d == null ? getFechaPedido()
                    : new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "ES")).format(d);
        } catch (ParseException e) {
            return getFechaPedido();
        }
    }
}
