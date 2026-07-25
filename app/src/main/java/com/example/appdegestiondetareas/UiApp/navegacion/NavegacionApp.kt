package com.example.appdegestiondetareas.UiApp.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appdegestiondetareas.viewmodel.TareasViewModel

@Composable
fun NavegacionApp(vm: TareasViewModel, modifier: Modifier = Modifier) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            com.example.appdegestiondetareas.UiApp.pantalla.PantallaInicio(nav, vm)
        }
        composable("nuevoPaso1") {
            com.example.appdegestiondetareas.UiApp.pantalla.CrearTarea1(nav, vm)
        }
        composable(
            route = "nuevoPaso2/{titulo}/{descripcion}/{prioridad}",
            arguments = listOf(
                navArgument("titulo") { type = NavType.StringType },
                navArgument("descripcion") { type = NavType.StringType },
                navArgument("prioridad") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val titulo = backStackEntry.arguments?.getString("titulo").orEmpty()
            val descripcion = backStackEntry.arguments?.getString("descripcion").orEmpty()
            val prioridad = backStackEntry.arguments?.getString("prioridad") ?: "BAJA"
            com.example.appdegestiondetareas.UiApp.pantalla.CrearTarea2(
                nav, vm, titulo, descripcion, prioridad
            )
        }
        composable("local") {
            com.example.appdegestiondetareas.UiApp.pantalla.ListaDetareasLocales(nav, vm)
        }
        composable(
            route = "editar/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            com.example.appdegestiondetareas.UiApp.pantalla.EditarTareas(nav, vm, id)
        }
        composable("remotas") {
            com.example.appdegestiondetareas.UiApp.pantalla.TareasApi(nav, vm)
        }
    }
}
