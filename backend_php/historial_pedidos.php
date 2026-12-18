<?php
// GET historial_pedidos.php
// {"estado":"ok","pedidos":[{id,fecha,nombre_cliente,direccion,num_articulos,base_imponible,iva,total,
//   lineas:[{producto_id,nombre,imagen_url,cantidad,precio_unitario,subtotal}]}]}

header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php"; // $conexion (PDO)

try {
    // Cabeceras con el número de artículos (suma de unidades), del más reciente al más antiguo
    $consulta = $conexion->query(
        "SELECT p.id, p.fecha, p.nombre_cliente, p.direccion, p.base_imponible, p.iva, p.total,
                COALESCE(SUM(l.cantidad), 0) AS num_articulos
         FROM pedidos p
         LEFT JOIN lineas_pedido l ON l.pedido_id = p.id
         GROUP BY p.id
         ORDER BY p.fecha DESC, p.id DESC"
    );

    $pedidos = []; // id => pedido, para colgarle después sus líneas
    foreach ($consulta->fetchAll(PDO::FETCH_ASSOC) as $fila) {
        $id = (int) $fila["id"];
        $pedidos[$id] = [
            "id" => $id,
            "fecha" => $fila["fecha"],
            "nombre_cliente" => $fila["nombre_cliente"],
            "direccion" => $fila["direccion"],
            "num_articulos" => (int) $fila["num_articulos"],
            "base_imponible" => (float) $fila["base_imponible"],
            "iva" => (float) $fila["iva"],
            "total" => (float) $fila["total"],
            "lineas" => [],
        ];
    }

    // Detalle de todas las líneas en una sola consulta
    $consulta = $conexion->query(
        "SELECT l.pedido_id, l.producto_id, pr.nombre, pr.imagen_url, l.cantidad, l.precio_unitario
         FROM lineas_pedido l
         JOIN productos pr ON pr.id = l.producto_id
         ORDER BY l.pedido_id, l.id"
    );
    foreach ($consulta->fetchAll(PDO::FETCH_ASSOC) as $fila) {
        $pedidoId = (int) $fila["pedido_id"];
        if (!isset($pedidos[$pedidoId])) {
            continue;
        }
        $cantidad = (int) $fila["cantidad"];
        $precio = (float) $fila["precio_unitario"];
        $pedidos[$pedidoId]["lineas"][] = [
            "producto_id" => (int) $fila["producto_id"],
            "nombre" => $fila["nombre"],
            "imagen_url" => $fila["imagen_url"],
            "cantidad" => $cantidad,
            "precio_unitario" => $precio,
            "subtotal" => round($precio * $cantidad, 2),
        ];
    }

    echo json_encode(["estado" => "ok", "pedidos" => array_values($pedidos)], JSON_UNESCAPED_UNICODE);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["estado" => "error", "mensaje" => "Error al consultar el historial"], JSON_UNESCAPED_UNICODE);
}
