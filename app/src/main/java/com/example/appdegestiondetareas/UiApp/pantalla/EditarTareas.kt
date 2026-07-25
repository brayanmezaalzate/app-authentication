package com.example.appdegestiondetareas.UiApp.pantalla

import android.app.DatePickerDialog
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarTareas(navController: NavController, vm: TareasViewModel, id: Int) {
    val tareas by vm.tareas.collectAsState()
    val encontrada = remember(tareas, id) { tareas.firstOrNull { (it["id"] as Int) == id } }

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("BAJA") }
    var fechaLimite by remember { mutableStateOf<String?>(null) }
    var completada by remember { mutableStateOf(false) }

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(encontrada) {
        encontrada?.let {
            titulo = it["titulo"] as String
            descripcion = (it["descripcion"] as String?) ?: ""
            prioridad = it["prioridad"] as String
            fechaLimite = it["fechaLimite"] as String?
            completada = ((it["completada"] as Int) == 1)
        }
    }

    val calendario = Calendar.getInstance()
    val hoy = LocalDate.now()

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editar tarea", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("ALTA", "MEDIA", "BAJA").forEach { nivel ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = prioridad == nivel, onClick = { prioridad = nivel })
                    Text(nivel, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    val listener = DatePickerDialog.OnDateSetListener { _: DatePicker, y: Int, m: Int, d: Int ->
                        val seleccion = LocalDate.of(y, m + 1, d)
                        if (seleccion.isBefore(hoy)) {
                            Toast.makeText(ctx, "La fecha no puede ser anterior a hoy", Toast.LENGTH_SHORT).show()
                        } else {
                            fechaLimite = seleccion.format(DateTimeFormatter.ISO_DATE)
                        }
                    }
                    DatePickerDialog(
                        ctx,
                        listener,
                        calendario.get(Calendar.YEAR),
                        calendario.get(Calendar.MONTH),
                        calendario.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
            ) {
                Text(if (fechaLimite == null) "Seleccionar fecha límite" else "Fecha: $fechaLimite")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = completada, onCheckedChange = { completada = it })
                Text("Completada")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (titulo.length < 3) {
                        Toast.makeText(ctx, "El título debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    scope.launch {
                        vm.actualizarTareaLocal(
                            id = id,
                            titulo = titulo,
                            descripcion = descripcion.ifBlank { null },
                            prioridad = prioridad,
                            fechaLimite = fechaLimite,
                            completada = if (completada) 1 else 0
                        ) { ok ->
                            if (ok) {
                                Toast.makeText(ctx, "Tarea actualizada", Toast.LENGTH_SHORT).show()
                                navController.navigate("listaLocal") {
                                    popUpTo("inicio") { inclusive = false }
                                }
                            } else {
                                Toast.makeText(ctx, "No se pudo actualizar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Guardar cambios") }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        vm.eliminarTareaLocal(id) { ok ->
                            if (ok) {
                                Toast.makeText(ctx, "Tarea eliminada", Toast.LENGTH_SHORT).show()
                                navController.navigate("listaLocal") {
                                    popUpTo("inicio") { inclusive = false }
                                }
                            } else {
                                Toast.makeText(ctx, "No se pudo eliminar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(),
                modifier = Modifier.weight(1f)
            ) { Text("Eliminar") }
        }
    }
}
