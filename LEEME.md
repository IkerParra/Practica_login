# FreshMarket — Código de Persona 1 (Java + Retrofit + Glide)

## Cómo usarlo
1. Crea un proyecto "Empty Views Activity" en Android Studio (lenguaje **Java**, package `com.example.freshmarket`).
   Si usas otro package, cambia los `package`/`import` de los .java.
2. Copia el contenido de `app/src/main/` encima del de tu proyecto (java + res).
3. Añade en `app/build.gradle` (bloque `dependencies`):
```
implementation 'com.google.android.material:material:1.12.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.squareup.retrofit2:retrofit:2.11.0'
implementation 'com.squareup.retrofit2:converter-gson:2.11.0'
implementation 'com.github.bumptech.glide:glide:4.16.0'
```
4. En `AndroidManifest.xml`:
```
<uses-permission android:name="android.permission.INTERNET" />

<application
    ...
    android:usesCleartextTraffic="true">
```
5. El tema de la app debe ser un tema Material (`Theme.Material3...` o `Theme.MaterialComponents...`), que es el que crea el asistente por defecto.
6. Arranca XAMPP y comprueba `http://localhost/freshmarket_api/productos.php` en el navegador del PC.
   Desde el emulador se usa `10.0.2.2` (ya está en `ApiClient`).

## Qué debe respetar Persona 2
- JSON de `productos.php`: `{"estado":"ok","productos":[{id,nombre,descripcion,categoria,precio,stock,imagen_url}]}`
- `FreshMarketDbHelper` incluido aquí es un mínimo funcional. Persona 2 puede ampliarlo, pero debe mantener
  `agregarOActualizar(ItemCarrito)` y `contarUnidades()`.
- `CarritoFragment` y `PedidosFragment` son marcadores: Persona 2 los sustituye.
- Tras cambiar el carrito (borrar, confirmar pedido...) debe llamar a
  `((MainActivity) requireActivity()).actualizarBadgeCarrito();`

---

# Código de Persona 2 (carrito, pedidos, historial, favoritos)

## Backend (`backend_php/`)
Contiene los cuatro PHP y `freshmarket_db.sql` (exportación de phpMyAdmin de Persona 1, con los 15 productos).

1. Importa `backend_php/freshmarket_db.sql` en phpMyAdmin dentro de una base de datos llamada `freshmarket_db`.
2. Copia los `.php` de `backend_php/` a `C:\xampp\htdocs\freshmarket_api\` (la ruta que usa `ApiClient`).

`crear_pedido.php` e `historial_pedidos.php` usan el `$conexion` (PDO) de `conexion.php` y las columnas del enunciado:
`pedidos(id, cliente_nombre, direccion, total, fecha_pedido)` y
`lineas_pedido(id, pedido_id, producto_id, cantidad, precio_unitario)`.

| Archivo | Método | Respuesta |
|---|---|---|
| `crear_pedido.php` | POST JSON `{"cliente_nombre","direccion","total","lineas":[{"producto_id","cantidad","precio_unitario"}]}` | HTTP 201 `{"estado":"ok","pedido_id":12,"total":5.19}` |
| `historial_pedidos.php` | GET (opcional `?cliente=Nombre`) | `{"estado":"ok","pedidos":[{id,fecha_pedido,cliente_nombre,direccion,num_articulos,base_imponible,iva,total,lineas:[...]}]}` |

Errores: `{"estado":"error","mensaje":"..."}`. `crear_pedido.php` usa una transacción: comprueba el stock
con `SELECT ... FOR UPDATE`, toma el precio de la BD (no el del móvil), guarda pedido + líneas y descuenta stock.
Si un producto no tiene stock suficiente no se guarda nada.

**IVA:** los precios llevan el IVA incluido, como en el ejemplo del enunciado (el total es la suma de las líneas).
Base imponible = total / 1,10 e IVA = total − base.

## Android
- `FreshMarketDbHelper` (v2): carrito completo (`obtenerCarrito`, `actualizarCantidad`, `eliminarDelCarrito`,
  `vaciarCarrito`) y tabla `favoritos_local`. Al pasar de v1 a v2 no se borra el carrito.
- `CarritoFragment`: lista desde SQLite, botones − / + y papelera (con «Deshacer»), base imponible, IVA incluido y total.
  «Confirmar pedido» pide nombre y dirección, envía el pedido y, si el servidor responde `ok`, vacía SQLite.
  Si XAMPP está apagado, muestra el error y el carrito se conserva.
- `PedidosFragment`: historial (nº, fecha, cliente, artículos, total). Al tocar un pedido se abre el detalle
  con sus productos en una hoja inferior (BottomSheetDialog).
- Catálogo: el corazón guarda/borra en `favoritos_local` y el chip «Favoritos» filtra la lista.
- Textos en `res/values/strings_persona2.xml`.
