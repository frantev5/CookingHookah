package com.example.practicafinalandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.practicafinalandroid.datos.RepositorioAutenticacion
import com.example.practicafinalandroid.datos.crearAutenticacion
import com.example.practicafinalandroid.ui.login.AccesoViewModel
import com.example.practicafinalandroid.ui.login.FlujoAcceso
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

class MainActivity : ComponentActivity() {
    private val modeloAcceso: AccesoViewModel by viewModels {
        viewModelFactory {
            initializer {
                val autenticacion = crearAutenticacion(applicationContext)
                AccesoViewModel(RepositorioAutenticacion(autenticacion))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaCookingHookah {
                FlujoAcceso(modeloAcceso)
            }
        }
    }
}
