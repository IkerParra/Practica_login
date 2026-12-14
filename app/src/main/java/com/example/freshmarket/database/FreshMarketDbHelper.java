package com.example.freshmarket.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.freshmarket.model.ItemCarrito;

/**
 * VERSIÓN MÍNIMA para que Persona 1 pueda probar el botón "Añadir".
 * Persona 2 la sustituye/amplía (listar, actualizar cantidad, borrar, vaciar...),
 * manteniendo estos dos métodos: agregarOActualizar() y contarUnidades().
 */
public class FreshMarketDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "freshmarket_local.db";
    private static final int DB_VERSION = 1;
    public static final String TABLA_CARRITO = "carrito_local";

    public FreshMarketDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLA_CARRITO + " ("
                + "id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "producto_id INTEGER UNIQUE NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "imagen_url TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CARRITO);
        onCreate(db);
    }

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

    /** Total de unidades en el carrito (para el badge del menú). */
    public int contarUnidades() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(SUM(cantidad), 0) FROM " + TABLA_CARRITO, null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }
}
