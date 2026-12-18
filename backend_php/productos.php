
<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php";

try {

    $categoria = $_GET["categoria"] ?? "";
    $busqueda = $_GET["q"] ?? "";

    $sql = "SELECT id, nombre, descripcion, categoria,
                   precio, stock, imagen_url
            FROM productos
            WHERE stock > 0";

    $parametros = [];

    if ($categoria !== "") {
        $sql .= " AND categoria = :categoria";
        $parametros[":categoria"] = $categoria;
    }

    if ($busqueda !== "") {
        $sql .= " AND nombre LIKE :busqueda";
        $parametros[":busqueda"] = "%".$busqueda."%";
    }

    $consulta = $conexion->prepare($sql);
    $consulta->execute($parametros);

    $productos = $consulta->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "estado" => "ok",
        "productos" => $productos
    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "estado" => "error",
        "mensaje" => "Error al consultar los productos"
    ]);

}
