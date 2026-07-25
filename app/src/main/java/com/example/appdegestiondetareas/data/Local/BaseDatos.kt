package com.example.appdegestiondetareas.data.Local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BaseDatos(contexto: Context) : SQLiteOpenHelper(contexto, DB_NOMBRE, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TBL(
              $C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
              $C_TITULO TEXT NOT NULL,
              $C_DESC TEXT,
              $C_PRIORIDAD TEXT NOT NULL,
              $C_FECHA_LIM TEXT,
              $C_ESTADO INTEGER NOT NULL DEFAULT 0,
              $C_CREADA_EN TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TBL")
        onCreate(db)
    }

    fun insertar(titulo: String, descripcion: String?, prioridad: String, fechaLimite: String?, creadaEnIso: String): Long {
        val v = ContentValues().apply {
            put(C_TITULO, titulo)
            put(C_DESC, descripcion)
            put(C_PRIORIDAD, prioridad)
            put(C_FECHA_LIM, fechaLimite)
            put(C_ESTADO, 0)
            put(C_CREADA_EN, creadaEnIso)
        }
        return writableDatabase.use { it.insert(TBL, null, v) }
    }

    fun actualizar(id: Int, titulo: String, descripcion: String?, prioridad: String, fechaLimite: String?, completada: Int): Int {
        val v = ContentValues().apply {
            put(C_TITULO, titulo)
            put(C_DESC, descripcion)
            put(C_PRIORIDAD, prioridad)
            put(C_FECHA_LIM, fechaLimite)
            put(C_ESTADO, completada)
        }
        return writableDatabase.use { it.update(TBL, v, "$C_ID=?", arrayOf(id.toString())) }
    }

    fun eliminar(id: Int): Int =
        writableDatabase.use { it.delete(TBL, "$C_ID=?", arrayOf(id.toString())) }

    fun obtenerTodas(): List<Map<String, Any>> {
        val r = mutableListOf<Map<String, Any>>()
        readableDatabase.use { db ->
            db.query(TBL, null, null, null, null, null, "$C_CREADA_EN DESC").use { c ->
                while (c.moveToNext()) {
                    r += mapOf(
                        "id" to c.getInt(c.getColumnIndexOrThrow(C_ID)),
                        "titulo" to c.getString(c.getColumnIndexOrThrow(C_TITULO)),
                        "descripcion" to c.getString(c.getColumnIndexOrThrow(C_DESC)),
                        "prioridad" to c.getString(c.getColumnIndexOrThrow(C_PRIORIDAD)),
                        "fechaLimite" to c.getString(c.getColumnIndexOrThrow(C_FECHA_LIM)),
                        "completada" to c.getInt(c.getColumnIndexOrThrow(C_ESTADO)),
                        "creadaEn" to c.getString(c.getColumnIndexOrThrow(C_CREADA_EN))
                    )
                }
            }
        }
        return r
    }

    companion object {
        const val DB_NOMBRE = "GestionTareas.db"
        const val DB_VERSION = 1
        const val TBL = "registro"
        const val C_ID = "id"
        const val C_TITULO = "titulo"
        const val C_DESC = "descripcion"
        const val C_PRIORIDAD = "prioridad"
        const val C_FECHA_LIM = "fechaLimite"
        const val C_ESTADO = "completada"
        const val C_CREADA_EN = "creadaEn"
    }
}
