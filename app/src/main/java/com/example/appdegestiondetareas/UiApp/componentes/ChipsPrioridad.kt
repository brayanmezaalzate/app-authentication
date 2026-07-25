package com.example.appdegestiondetareas.UiApp.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ChipPrioridad(nivel: String) {
    val tono = when (nivel.uppercase()) {
        "ALTA" -> Color(0xFFFFB3B3)
        "MEDIA" -> Color(0xFFFFE599)
        else -> Color(0xFFB2DFDB)
    }

    Surface(modifier = Modifier.padding(3.dp)) {
        Text(
            text = nivel,
            modifier = Modifier
                .background(tono)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
