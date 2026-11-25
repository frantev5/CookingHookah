package com.example.practicafinalandroid.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practicafinalandroid.R

private const val RUTA_ACCESO = "acceso"
private const val RUTA_REGISTRO = "registro"

@Composable
fun FlujoAcceso(modelo: AccesoViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val correoUsuario = estado.correoUsuario
    if (correoUsuario != null) {
        PantallaSesion(correoUsuario, modelo::cerrarSesion)
        return
    }

    val navegacion = rememberNavController()
    NavHost(navController = navegacion, startDestination = RUTA_ACCESO) {
        composable(RUTA_ACCESO) {
            PantallaAcceso(
                alEnviar = modelo::iniciarSesion,
                alCambiarPantalla = {
                    modelo.limpiarError()
                    navegacion.navigate(RUTA_REGISTRO) { launchSingleTop = true }
                },
                estado = estado,
                limpiarError = modelo::limpiarError
            )
        }
        composable(RUTA_REGISTRO) {
            val volver = remember(navegacion, modelo) {
                {
                    modelo.limpiarError()
                    navegacion.popBackStack()
                    Unit
                }
            }
            BackHandler {
                if (!estado.cargando) volver()
            }
            PantallaAcceso(
                alEnviar = modelo::crearCuenta,
                alCambiarPantalla = volver,
                estado = estado,
                limpiarError = modelo::limpiarError,
                esRegistro = true
            )
        }
    }
}

@Composable
private fun PantallaSesion(correo: String, cerrarSesion: () -> Unit) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .consumeWindowInsets(relleno)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.sesion_titulo),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = correo,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(onClick = cerrarSesion) {
                    Text(stringResource(R.string.sesion_cerrar))
                }
            }
        }
    }
}
