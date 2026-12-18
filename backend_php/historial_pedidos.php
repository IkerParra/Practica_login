<?php
// GET historial_pedidos.php[?cliente=Nombre]
// {"estado":"ok","pedidos":[{id,fecha_pedido,cliente_nombre,direccion,num_articulos,base_imponible,iva,total,
//   lineas:[{producto_id,nombre,imagen_url,cantidad,precio_unitario,subtotal}]}]}
//
// El total guardado lleva el IVA (10 %) incluido: base = total / 1,10 e IVA = total - base.

header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php"; // $conexion (PDO)

const IVA = 0.10;

try {
    // Cabeceras con el número de artículos (suma de unidades), del más reciente al más antiguo
    $sql = "SELECT p.id, p.fecha_pedido, p.cliente_nombre, p.direccion, p.total,
                   COALESCE(SUM(l.cantidad), 0) AS num_articulos
            FROM pedidos p
            LEFT JOIN lineas_pedido l ON l.pedido_id = p.id";
    $parametros = [];
    $cliente = trim($_GET["cliente"] ?? "");
    if ($cliente !== "") {
        $sql .= " WHERE p.cliente_nombre = :cliente";
        $parametros[":cliente"] = $cliente;
    }
    $sql .= " GROUP BY p.id ORDER BY p.fecha_pedido DESC, p.id DESC";

    $consulta = $conexion->prepare($sql);
    $consulta->execute($parametros);

    $pedidos = []; // id => pedido, para colgarle después sus líneas
    foreach ($consulta->fetchAll(PDO::FETCH_ASSOC) as $fila) {
        $id = (int) $fila["id"];
        $total = (float) $fila["total"];
        $base = round($total / (1 + IVA), 2);
        $pedidos[$id] = [
            "id" => $id,
            "fecha_pedido" => $fila["fecha_pedido"],
            "cliente_nombre" => $fila["cliente_nombre"],
            "direccion" => $fila["direccion"],
            "num_articulos" => (int) $fila["num_articulos"],
            "base_imponible" => $base,
            "iva" => round($total - $base, 2),
            "total" => $total,
            "lineas" => [],
        ];
    }

    if ($pedidos) {
        // Detalle de las líneas de esos pedidos en una sola consulta
        $marcadores = implode(",", array_fill(0, count($pedidos), "?"));
        $consulta = $conexion->prepare(
            "SELECT l.pedido_id, l.producto_id, pr.nombre, pr.imagen_url, l.cantidad, l.precio_unitario
             FROM lineas_pedido l
             JOIN productos pr ON pr.id = l.producto_id
             WHERE l.pedido_id IN ($marcadores)
             ORDER BY l.pedido_id, l.id"
        );
        $consulta->execute(array_keys($pedidos));

        foreach ($consulta->fetchAll(PDO::FETCH_ASSOC) as $fila) {
            $cantidad = (int) $fila["cantidad"];
            $precio = (float) $fila["precio_unitario"];
            $pedidos[(int) $fila["pedido_id"]]["lineas"][] = [
                "producto_id" => (int) $fila["producto_id"],
                "nombre" => $fila["nombre"],
                "imagen_url" => $fila["imagen_url"],
                "cantidad" => $cantidad,
                "precio_unitario" => $precio,
                "subtotal" => round($precio * $cantidad, 2),
            ];
        }
    }

    echo json_encode(["estado" => "ok", "pedidos" => array_values($pedidos)], JSON_UNESCAPED_UNICODE);
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["estado" => "error", "mensaje" => "Error al consultar el historial"], JSON_UNESCAPED_UNICODE);
}
