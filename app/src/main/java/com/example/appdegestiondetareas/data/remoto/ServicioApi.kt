package com.example.appdegestiondetareas.data.remoto

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET

data class TareaApi(
    @SerializedName("userId") val usuarioId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val titulo: String,
    @SerializedName("completed") val completada: Boolean
)

interface ServicioApi {
    @GET("todos")
    suspend fun listarTareas(): Response<List<TareaApi>>
}
