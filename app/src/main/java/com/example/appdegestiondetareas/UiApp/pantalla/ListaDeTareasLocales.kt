package com.example.appdegestiondetareas.UiApp.pantalla

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.UiApp.componentes.FilaTareas
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import kotlinx.coroutines.launch
import com.google.accompanist.flowlayout.FlowRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaDetareasLocales(nav: NavController, vm: TareasViewModel) {
    val tareas by vm.tareas.collectAsState()
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    var estadoFiltro by remember { mutableStateOf("TODAS") }
    var prioridadFiltro by remember { mutableStateOf("TODAS") }

    LaunchedEffect(Unit) { vm.cargarTareasLocales() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("nuevoPaso1") }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Mis tareas", style = MaterialTheme.typography.headlineSmall)

            FlowRow(mainAxisSpacing = 10.dp, crossAxisSpacing = 10.dp) {
                Button(onClick = {
                    estadoFiltro = "TODAS"
                    prioridadFiltro = "TODAS"
                }) { Text("Todas") }

                Button(onClick = { estadoFiltro = "PENDIENTES" }) { Text("Pendientes") }
                Button(onClick = { estadoFiltro = "COMPLETADAS" }) { Text("Completadas") }

                Button(onClick = { prioridadFiltro = "ALTA" }) { Text("Alta") }
                Button(onClick = { prioridadFiltro = "MEDIA" }) { Text("Media") }
                Button(onClick = { prioridadFiltro = "BAJA" }) { Text("Baja") }
            }

            Spacer(Modifier.height(8.dp))

            val listaFiltrada = tareas.filter { t ->
                val done = (t["completada"] as Int) == 1
                val prio = t["prioridad"] as String

                val estadoOk = when (estadoFiltro) {
                    "PENDIENTES" -> !done
                    "COMPLETADAS" -> done
                    else -> true
                }
                val prioOk = prioridadFiltro == "TODAS" || prio == prioridadFiltro
                estadoOk && prioOk
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listaFiltrada) { t ->
                    FilaTareas(
                        data = t,
                        onEdit = {
                            val id = t["id"] as Int
                            nav.navigate("editar/$id")
                        },
                        onRemove = {
                            val id = t["id"] as Int
                            scope.launch {
                                vm.eliminarTareaLocal(id) { ok ->
                                    Toast.makeText(
                                        ctx,
                                        if (ok) "Tarea eliminada" else "Error al eliminar",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onCheck = { checked ->
                            val id = t["id"] as Int
                            val titulo = t["titulo"] as String
                            val desc = t["descripcion"] as String?
                            val prio = t["prioridad"] as String
                            val fecha = t["fechaLimite"] as String?
                            val flag = if (checked) 1 else 0

                            scope.launch {
                                vm.actualizarTareaLocal(id, titulo, desc, prio, fecha, flag) { }
                            }
                        }
                    )
                }
            }
        }
    }
}
