<?php
// POST crear_pedido.php  (cuerpo JSON, formato del enunciado)
// Entrada: {"cliente_nombre":"Laura","direccion":"Calle Mayor 14","total":5.19,
//           "lineas":[{"producto_id":1,"cantidad":2,"precio_unitario":1.15}]}
// Salida:  {"estado":"ok","pedido_id":12,"total":5.19}
//          {"estado":"error","mensaje":"Stock insuficiente de Leche (quedan 1)"}
//
// Los precios llevan el IVA incluido: total = suma de (precio x cantidad).
// El precio y el total se toman de la BD, no de lo que envía el móvil.

header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php"; // $conexion (PDO)

function responder(array $datos, int $codigoHttp = 200): void
{
    http_response_code($codigoHttp);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE);
    exit;
}

function responderError(string $mensaje, int $codigoHttp = 200): void
{
    responder(["estado" => "error", "mensaje" => $mensaje], $codigoHttp);
}

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    responderError("Método no permitido: usa POST", 405);
}

$datos = json_decode(file_get_contents("php://input"), true);
if (!is_array($datos)) {
    responderError("El cuerpo del pedido no es un JSON válido (UTF-8)");
}
$clienteNombre = trim($datos["cliente_nombre"] ?? "");
$direccion = trim($datos["direccion"] ?? "");
$lineasRecibidas = $datos["lineas"] ?? [];

if ($clienteNombre === "" || $direccion === "") {
    responderError("Faltan el nombre o la dirección del cliente");
}
if (!is_array($lineasRecibidas) || count($lineasRecibidas) === 0) {
    responderError("El carrito está vacío");
}

// Agrupa por producto por si llega repetido: producto_id => cantidad
$cantidades = [];
foreach ($lineasRecibidas as $linea) {
    $productoId = (int) ($linea["producto_id"] ?? 0);
    $cantidad = (int) ($linea["cantidad"] ?? 0);
    if ($productoId <= 0 || $cantidad <= 0) {
        responderError("Hay una línea del pedido con datos no válidos");
    }
    $cantidades[$productoId] = ($cantidades[$productoId] ?? 0) + $cantidad;
}

try {
    $conexion->beginTransaction();

    // 1. Comprobar stock con el precio actual de la BD.
    //    FOR UPDATE bloquea las filas hasta el commit para que dos compras a la vez no dejen stock negativo.
    $consultaProducto = $conexion->prepare(
        "SELECT nombre, precio, stock FROM productos WHERE id = :id FOR UPDATE"
    );
    $lineas = [];
    $total = 0.0;
    foreach ($cantidades as $productoId => $cantidad) {
        $consultaProducto->execute([":id" => $productoId]);
        $producto = $consultaProducto->fetch(PDO::FETCH_ASSOC);

        if (!$producto) {
            $conexion->rollBack();
            responderError("El producto $productoId ya no existe");
        }
        if ((int) $producto["stock"] < $cantidad) {
            $conexion->rollBack();
            responderError("Stock insuficiente de {$producto["nombre"]} (quedan {$producto["stock"]})");
        }

        $precio = (float) $producto["precio"];
        $total += $precio * $cantidad;
        $lineas[] = ["producto_id" => $productoId, "cantidad" => $cantidad, "precio" => $precio];
    }
    $total = round($total, 2);

    // 2. Cabecera del pedido (fecha_pedido la pone MySQL)
    $insertarPedido = $conexion->prepare(
        "INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (:cliente, :direccion, :total)"
    );
    $insertarPedido->execute([
        ":cliente" => $clienteNombre,
        ":direccion" => $direccion,
        ":total" => $total,
    ]);
    $pedidoId = (int) $conexion->lastInsertId();

    // 3. Líneas y descuento de stock
    $insertarLinea = $conexion->prepare(
        "INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario)
         VALUES (:pedido, :producto, :cantidad, :precio)"
    );
    $descontarStock = $conexion->prepare(
        "UPDATE productos SET stock = stock - :cantidad WHERE id = :id"
    );
    foreach ($lineas as $linea) {
        $insertarLinea->execute([
            ":pedido" => $pedidoId,
            ":producto" => $linea["producto_id"],
            ":cantidad" => $linea["cantidad"],
            ":precio" => $linea["precio"],
        ]);
        $descontarStock->execute([":cantidad" => $linea["cantidad"], ":id" => $linea["producto_id"]]);
    }

    $conexion->commit();
    responder(["estado" => "ok", "pedido_id" => $pedidoId, "total" => $total], 201);
} catch (PDOException $e) {
    if ($conexion->inTransaction()) {
        $conexion->rollBack();
    }
    responderError("Error al registrar el pedido", 500);
}
