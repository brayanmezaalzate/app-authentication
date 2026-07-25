package com.example.appdegestiondetareas.UiApp.pantalla

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appdegestiondetareas.viewmodel.TareasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(nav: NavController, vm: TareasViewModel) {
    LaunchedEffect(Unit) { vm.cargarTareasLocales() }

    val tareas by vm.tareas.collectAsState()
    val total = tareas.size
    val completas = tareas.count { (it["completada"] as Int) == 1 }
    val pendientes = total - completas

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Panel de tareas", style = MaterialTheme.typography.headlineSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Total"); Text("$total")
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Pendientes"); Text("$pendientes")
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Completadas"); Text("$completas")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { nav.navigate("nuevoPaso1") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Crear nueva tarea") }

            Button(
                onClick = { nav.navigate("local") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ver mis tareas") }

            OutlinedButton(
                onClick = { nav.navigate("remotas") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tareas de la API") }
        }
    }
}
