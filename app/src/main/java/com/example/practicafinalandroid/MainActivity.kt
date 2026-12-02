package com.example.practicafinalandroid

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.practicafinalandroid.datos.AjustesTema
import com.example.practicafinalandroid.datos.ModoTema
import com.example.practicafinalandroid.datos.RepositorioAutenticacion
import com.example.practicafinalandroid.datos.crearAutenticacion
import com.example.practicafinalandroid.ui.login.AccesoViewModel
import com.example.practicafinalandroid.ui.login.FlujoAcceso
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

class MainActivity : ComponentActivity() {
    private val ajustesTema by lazy { AjustesTema(applicationContext) }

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
        val modoInicial = ajustesTema.obtenerModoTema()
        setContent {
            var modoTema by remember { mutableStateOf(modoInicial) }
            val temaOscuro = when (modoTema) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) {
                        temaOscuro
                    },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.argb(230, 255, 255, 255),
                        Color.argb(128, 27, 27, 27)
                    ) { temaOscuro }
                )
            }

            TemaCookingHookah(temaOscuro = temaOscuro) {
                FlujoAcceso(
                    modeloAcceso,
                    modoTema,
                    alCambiarTema = { nuevoModo ->
                        modoTema = nuevoModo
                        ajustesTema.guardarModoTema(nuevoModo)
                    }
                )
            }
        }
    }
}
