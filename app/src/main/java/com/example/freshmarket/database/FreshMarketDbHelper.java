package com.example.freshmarket.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.freshmarket.model.ItemCarrito;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Base de datos local (SQLite).
 * - carrito_local: carrito de la compra, persiste aunque se cierre la app.
 * - favoritos_local: ids de los productos marcados con el corazón.
 */
public class FreshMarketDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "freshmarket_local.db";
    private static final int DB_VERSION = 2; // v2: tabla favoritos_local
    public static final String TABLA_CARRITO = "carrito_local";
    public static final String TABLA_FAVORITOS = "favoritos_local";

    private static final String CREAR_CARRITO = "CREATE TABLE " + TABLA_CARRITO + " ("
            + "id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "producto_id INTEGER UNIQUE NOT NULL, "
            + "nombre TEXT NOT NULL, "
            + "precio REAL NOT NULL, "
            + "cantidad INTEGER NOT NULL, "
            + "imagen_url TEXT)";

    private static final String CREAR_FAVORITOS = "CREATE TABLE " + TABLA_FAVORITOS + " ("
            + "producto_id INTEGER PRIMARY KEY)";

    public FreshMarketDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREAR_CARRITO);
        db.execSQL(CREAR_FAVORITOS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Se añade la tabla nueva sin borrar el carrito que ya tuviera el usuario
        if (oldVersion < 2) {
            db.execSQL(CREAR_FAVORITOS);
        }
    }

    // ======================= CARRITO =======================

    /** INSERT si el producto no está; si ya está, suma la cantidad (UPDATE). */
    public void agregarOActualizar(ItemCarrito item) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String[] args = { String.valueOf(item.getProductoId()) };
            Cursor c = db.rawQuery("SELECT cantidad FROM " + TABLA_CARRITO
                    + " WHERE producto_id = ?", args);
            ContentValues cv = new ContentValues();
            if (c.moveToFirst()) {
                cv.put("cantidad", c.getInt(0) + item.getCantidad());
                db.update(TABLA_CARRITO, cv, "producto_id = ?", args);
            } else {
                cv.put("producto_id", item.getProductoId());
                cv.put("nombre", item.getNombre());
                cv.put("precio", item.getPrecio());
                cv.put("cantidad", item.getCantidad());
                cv.put("imagen_url", item.getImagenUrl());
                db.insert(TABLA_CARRITO, null, cv);
            }
            c.close();
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Todas las líneas del carrito, en el orden en que se añadieron. */
    public List<ItemCarrito> obtenerCarrito() {
        List<ItemCarrito> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id_local, producto_id, nombre, precio, cantidad, imagen_url FROM "
                + TABLA_CARRITO + " ORDER BY id_local", null);
        while (c.moveToNext()) {
            ItemCarrito item = new ItemCarrito(c.getInt(1), c.getString(2), c.getDouble(3),
                    c.getInt(4), c.getString(5));
            item.setIdLocal(c.getInt(0));
            items.add(item);
        }
        c.close();
        return items;
    }

    /** Fija la cantidad de un producto. Con 0 o menos, lo elimina del carrito. */
    public void actualizarCantidad(int productoId, int cantidad) {
        if (cantidad <= 0) {
            eliminarDelCarrito(productoId);
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put("cantidad", cantidad);
        getWritableDatabase().update(TABLA_CARRITO, cv, "producto_id = ?",
                new String[]{ String.valueOf(productoId) });
    }

    public void eliminarDelCarrito(int productoId) {
        getWritableDatabase().delete(TABLA_CARRITO, "producto_id = ?",
                new String[]{ String.valueOf(productoId) });
    }

    /** Se llama tras confirmar el pedido en el servidor. */
    public void vaciarCarrito() {
        getWritableDatabase().delete(TABLA_CARRITO, null, null);
    }

    /** Total de unidades en el carrito (para el badge del menú). */
    public int contarUnidades() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(SUM(cantidad), 0) FROM " + TABLA_CARRITO, null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    // ======================= FAVORITOS =======================

    public void agregarFavorito(int productoId) {
        ContentValues cv = new ContentValues();
        cv.put("producto_id", productoId);
        getWritableDatabase().insertWithOnConflict(TABLA_FAVORITOS, null, cv,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void eliminarFavorito(int productoId) {
        getWritableDatabase().delete(TABLA_FAVORITOS, "producto_id = ?",
                new String[]{ String.valueOf(productoId) });
    }

    public Set<Integer> obtenerFavoritos() {
        Set<Integer> ids = new HashSet<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT producto_id FROM " + TABLA_FAVORITOS, null);
        while (c.moveToNext()) ids.add(c.getInt(0));
        c.close();
        return ids;
    }
}
