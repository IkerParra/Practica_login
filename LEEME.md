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
