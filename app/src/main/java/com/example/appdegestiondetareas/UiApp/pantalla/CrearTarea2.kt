package com.example.appdegestiondetareas.UiApp.pantalla

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearTarea2(
    nav: NavController,
    vm: TareasViewModel,
    titulo: String,
    descripcion: String,
    prioridad: String
) {
    val ctx = LocalContext.current
    var fecha by remember { mutableStateOf<String?>(null) }
    var errFecha by remember { mutableStateOf<String?>(null) }
    var errGuardar by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Nueva tarea — Paso 2", style = MaterialTheme.typography.headlineSmall)
        Text("Título: $titulo")
        Text("Prioridad: $prioridad")
        Text("Descripción: ${if (descripcion == " ") "" else descripcion}")

        val calendario = Calendar.getInstance()
        val hoy = LocalDate.now()

        Button(
            onClick = {
                val listener = DatePickerDialog.OnDateSetListener { _: DatePicker, y: Int, m: Int, d: Int ->
                    val seleccion = LocalDate.of(y, m + 1, d)
                    if (seleccion.isBefore(hoy)) {
                        errFecha = "La fecha no puede ser anterior a hoy"
                        fecha = null
                    } else {
                        fecha = seleccion.format(DateTimeFormatter.ISO_DATE)
                        errFecha = null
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
        ) { Text(if (fecha == null) "Seleccionar fecha límite" else "Fecha: $fecha") }

        if (errFecha != null) {
            Text(errFecha ?: "", color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                vm.crearTareaLocal(
                    titulo = titulo,
                    descripcion = if (descripcion == " ") null else descripcion,
                    prioridad = prioridad,
                    fechaLimite = fecha
                ) { ok ->
                    if (ok) {
                        nav.navigate("local") { popUpTo("home") { inclusive = false } }
                    } else {
                        errGuardar = "Error al guardar la tarea. Inténtalo de nuevo."
                    }
                }
            },
            enabled = errFecha == null
        ) { Text("Guardar Tarea") }

        if (errGuardar != null) {
            Text(errGuardar ?: "", color = MaterialTheme.colorScheme.error)
        }
    }
}
