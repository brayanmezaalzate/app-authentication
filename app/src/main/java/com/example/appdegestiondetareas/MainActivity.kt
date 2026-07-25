package com.example.appdegestiondetareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModelProvider
import com.example.appdegestiondetareas.data.repositorio.RepositorioTareas
import com.example.appdegestiondetareas.UiApp.navegacion.NavegacionApp
import com.example.appdegestiondetareas.viewmodel.TareasViewModel
import com.example.appdegestiondetareas.viewmodel.TareasViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var vm: TareasViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repositorio = RepositorioTareas(applicationContext)
        val factory = TareasViewModelFactory(repositorio)
        vm = ViewModelProvider(this, factory)[TareasViewModel::class.java]

        setContent {
            MaterialTheme {
                NavegacionApp(vm = vm)
            }
        }
    }
}