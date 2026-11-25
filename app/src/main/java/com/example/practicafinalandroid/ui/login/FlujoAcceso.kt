package com.example.practicafinalandroid.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practicafinalandroid.ui.inicio.PantallaInicio

private const val RUTA_ACCESO = "acceso"
private const val RUTA_REGISTRO = "registro"
private const val RUTA_INICIO = "inicio"

@Composable
fun FlujoAcceso(modelo: AccesoViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val correoUsuario = estado.correoUsuario
    if (correoUsuario != null) {
        val navegacion = rememberNavController()
        NavHost(navController = navegacion, startDestination = RUTA_INICIO) {
            composable(RUTA_INICIO) {
                PantallaInicio(correoUsuario, modelo::cerrarSesion)
            }
        }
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
