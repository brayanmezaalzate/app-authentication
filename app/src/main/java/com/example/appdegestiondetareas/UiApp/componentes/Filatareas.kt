package com.example.appdegestiondetareas.UiApp.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FilaTareas(
    data: Map<String, Any>,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    onCheck: (Boolean) -> Unit
) {
    val titulo = data["titulo"] as String
    val fecha = data["fechaLimite"] as String?
    val prioridad = data["prioridad"] as String
    val completada = (data["completada"] as Int) == 1

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text(fecha ?: "Sin límite", style = MaterialTheme.typography.bodySmall)
        }

        ChipPrioridad(nivel = prioridad)

        Checkbox(
            checked = completada,
            onCheckedChange = onCheck
        )

        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = null)
        }

        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Delete, contentDescription = null)
        }
    }
}
