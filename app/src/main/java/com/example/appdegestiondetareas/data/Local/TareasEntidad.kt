package com.example.appdegestiondetareas.data.Local

data class TareasEntidad (
    val id: Int = 0,
    val titulo: String,
    val descripcion: String? = "",
    val prioridad: String,
    val fechaLimite: String? = "",
    val completada: Boolean = false
)