package com.example.appdegestiondetareas.UiApp.pantalla

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearTarea1(nav: NavController, vm: TareasViewModel) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("BAJA") }

    val errorTitulo = when {
        titulo.isBlank() -> "El título es obligatorio"
        titulo.length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Nueva tarea — Paso 1", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título") },
            isError = errorTitulo != null,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorTitulo != null) {
            Text(errorTitulo, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("ALTA", "MEDIA", "BAJA").forEach { nivel ->
                Row {
                    RadioButton(selected = prioridad == nivel, onClick = { prioridad = nivel })
                    Text(nivel, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Button(
            onClick = {
                val descSafe = if (descripcion.isEmpty()) " " else descripcion
                val t = URLEncoder.encode(titulo, StandardCharsets.UTF_8.toString())
                val d = URLEncoder.encode(descSafe, StandardCharsets.UTF_8.toString())
                val p = URLEncoder.encode(prioridad, StandardCharsets.UTF_8.toString())
                nav.navigate("nuevoPaso2/$t/$d/$p")
            },
            enabled = errorTitulo == null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continuar") }
    }
}
