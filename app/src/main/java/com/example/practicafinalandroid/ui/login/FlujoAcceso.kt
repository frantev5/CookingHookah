package com.example.practicafinalandroid.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practicafinalandroid.datos.RepositorioFavoritos
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.inicio.PantallaInicio
import com.example.practicafinalandroid.ui.mezclas.PantallaDetalleMezcla

private const val RUTA_ACCESO = "acceso"
private const val RUTA_REGISTRO = "registro"
private const val RUTA_INICIO = "inicio"
private const val RUTA_DETALLE = "detalle"
private const val ARG_ID_MEZCLA = "idMezcla"

@Composable
fun FlujoAcceso(modelo: AccesoViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val correoUsuario = estado.correoUsuario
    val idUsuario = estado.idUsuario

    if (correoUsuario != null && idUsuario != null) {
        key(idUsuario) {
            FlujoConSesion(correoUsuario, idUsuario, modelo::cerrarSesion)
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

@Composable
private fun FlujoConSesion(correoUsuario: String, idUsuario: String, alCerrarSesion: () -> Unit) {
    val navegacion = rememberNavController()
    val contexto = LocalContext.current
    val favoritos = remember(contexto) { RepositorioFavoritos(contexto) }

    NavHost(navController = navegacion, startDestination = RUTA_INICIO) {
        composable(RUTA_INICIO) {
            PantallaInicio(
                correo = correoUsuario,
                alCerrarSesion = alCerrarSesion,
                alAbrirMezcla = { idMezcla ->
                    navegacion.navigate("$RUTA_DETALLE/$idMezcla") { launchSingleTop = true }
                }
            )
        }
        composable(
            route = "$RUTA_DETALLE/{$ARG_ID_MEZCLA}",
            arguments = listOf(navArgument(ARG_ID_MEZCLA) { type = NavType.StringType })
        ) { entrada ->
            val idMezcla = entrada.arguments?.getString(ARG_ID_MEZCLA)
            val mezcla = mezclasComunidad.firstOrNull { it.id == idMezcla }
            var esFavorita by remember(idUsuario, mezcla?.id) {
                mutableStateOf(mezcla?.let { favoritos.esFavorita(idUsuario, it.id) } ?: false)
            }
            PantallaDetalleMezcla(
                mezcla = mezcla,
                esFavorita = esFavorita,
                alVolver = { navegacion.popBackStack() },
                alCambiarFavorita = {
                    if (mezcla != null) {
                        val guardarEnFavoritos = !esFavorita
                        favoritos.guardar(idUsuario, mezcla.id, guardarEnFavoritos)
                        esFavorita = guardarEnFavoritos
                    }
                }
            )
        }
    }
}
