package com.example.appdegestiondetareas.data.repositorio

import android.content.Context
import com.example.appdegestiondetareas.data.Local.BaseDatos
import com.example.appdegestiondetareas.data.remoto.InstaciaRetrofit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RepositorioTareas(contexto: Context) {

    private val base = BaseDatos(contexto)

    suspend fun crear(titulo: String, descripcion: String?, prioridad: String, fechaLimite: String?) =
        withContext(Dispatchers.IO) {
            base.insertar(titulo, descripcion, prioridad, fechaLimite, java.time.Instant.now().toString())
        }

    suspend fun obtener() = withContext(Dispatchers.IO) {
        base.obtenerTodas()
    }

    suspend fun actualizar(id: Int, titulo: String, descripcion: String?, prioridad: String, fechaLimite: String?, completada: Int) =
        withContext(Dispatchers.IO) {
            base.actualizar(id, titulo, descripcion, prioridad, fechaLimite, completada)
        }

    suspend fun eliminar(id: Int) =
        withContext(Dispatchers.IO) {
            base.eliminar(id)
        }

    suspend fun obtenerRemotas() = withContext(Dispatchers.IO) {
        InstaciaRetrofit.api.listarTareas()
    }
}
