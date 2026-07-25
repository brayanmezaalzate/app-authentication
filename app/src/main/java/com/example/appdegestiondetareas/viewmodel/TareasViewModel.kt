package com.example.appdegestiondetareas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.appdegestiondetareas.data.repositorio.RepositorioTareas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class EstadoUI {
    data object Inactivo : EstadoUI()
    data object Cargando : EstadoUI()
    data class Exito(val datos: Any?) : EstadoUI()
    data class Error(val mensaje: String) : EstadoUI()
}

class TareasViewModel(private val repositorio: RepositorioTareas) : ViewModel() {

    private val _tareas = MutableStateFlow<List<Map<String, Any>>>(emptyList())
    val tareas: StateFlow<List<Map<String, Any>>> = _tareas

    private val _estadoApi = MutableStateFlow<EstadoUI>(EstadoUI.Inactivo)
    val estadoApi: StateFlow<EstadoUI> = _estadoApi

    fun cargarTareasLocales() {
        viewModelScope.launch {
            _tareas.value = repositorio.obtener()
        }
    }

    fun crearTareaLocal(
        titulo: String,
        descripcion: String?,
        prioridad: String,
        fechaLimite: String?,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val id = repositorio.crear(titulo, descripcion, prioridad, fechaLimite)
            onResultado(id != -1L)
            cargarTareasLocales()
        }
    }

    fun actualizarTareaLocal(
        id: Int,
        titulo: String,
        descripcion: String?,
        prioridad: String,
        fechaLimite: String?,
        completada: Int,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val filas = repositorio.actualizar(id, titulo, descripcion, prioridad, fechaLimite, completada)
            onResultado(filas > 0)
            cargarTareasLocales()
        }
    }

    fun eliminarTareaLocal(id: Int, onResultado: (Boolean) -> Unit) {
        viewModelScope.launch {
            val filas = repositorio.eliminar(id)
            onResultado(filas > 0)
            cargarTareasLocales()
        }
    }

    fun obtenerTareasRemotas() {
        viewModelScope.launch {
            _estadoApi.value = EstadoUI.Cargando
            try {
                val resp = repositorio.obtenerRemotas()
                _estadoApi.value = if (resp.isSuccessful) {
                    EstadoUI.Exito(resp.body())
                } else {
                    EstadoUI.Error("Error servidor: ${resp.code()}")
                }
            } catch (e: Exception) {
                _estadoApi.value = EstadoUI.Error(e.message ?: "Error de conexión")
            }
        }
    }
}

class TareasViewModelFactory(private val repositorio: RepositorioTareas) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TareasViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TareasViewModel(repositorio) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
