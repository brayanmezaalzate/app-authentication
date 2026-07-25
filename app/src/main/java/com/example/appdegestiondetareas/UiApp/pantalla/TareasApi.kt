package com.example.appdegestiondetareas.UiApp.pantalla

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import com.example.appdegestiondetareas.viewmodel.EstadoUI
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasApi(nav: NavController, vm: TareasViewModel) {
    val estado by vm.estadoApi.collectAsState()
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tareas (API)", style = MaterialTheme.typography.headlineSmall)

        when (estado) {
            is EstadoUI.Cargando -> {
                CircularProgressIndicator()
            }
            is EstadoUI.Error -> {
                val msg = (estado as EstadoUI.Error).mensaje
                Text("Error: $msg", color = MaterialTheme.colorScheme.error)
                Button(onClick = { vm.obtenerTareasRemotas() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Reintentar")
                }
            }
            is EstadoUI.Exito -> {
                val lista = (estado as EstadoUI.Exito).datos as? List<*>
                if (lista.isNullOrEmpty()) {
                    Text("No hay datos")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(lista) { item ->
                            when (item) {
                                is com.example.appdegestiondetareas.data.remoto.TareaApi -> {
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(item.titulo, style = MaterialTheme.typography.titleMedium)
                                            Text(if (item.completada) "Completada" else "Pendiente")
                                            Spacer(Modifier.height(6.dp))
                                            Button(onClick = {
                                                scope.launch {
                                                    vm.crearTareaLocal(
                                                        titulo = item.titulo,
                                                        descripcion = null,
                                                        prioridad = if (item.completada) "BAJA" else "MEDIA",
                                                        fechaLimite = null
                                                    ) { ok ->
                                                        if (ok) {
                                                            Toast.makeText(ctx, "Tarea agregada", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            }) { Text("Agregar a Mis Tareas") }
                                        }
                                    }
                                }
                                else -> {
                                    val map = item as? Map<String, Any?>
                                    val titulo = (map?.get("title") as? String).orEmpty()
                                    val done = map?.get("completed") as? Boolean ?: false
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(titulo, style = MaterialTheme.typography.titleMedium)
                                            Text(if (done) "Completada" else "Pendiente")
                                            Spacer(Modifier.height(6.dp))
                                            Button(onClick = {
                                                scope.launch {
                                                    vm.crearTareaLocal(
                                                        titulo = titulo,
                                                        descripcion = null,
                                                        prioridad = if (done) "BAJA" else "MEDIA",
                                                        fechaLimite = null
                                                    ) { ok ->
                                                        if (ok) {
                                                            Toast.makeText(ctx, "Tarea agregada", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            }) { Text("Agregar a Mis Tareas") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                Button(onClick = { vm.obtenerTareasRemotas() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cargar tareas desde API")
                }
            }
        }
    }
}
