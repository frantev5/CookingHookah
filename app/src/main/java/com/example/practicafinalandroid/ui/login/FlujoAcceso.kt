package com.example.practicafinalandroid.ui.login

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.ModoTema
import com.example.practicafinalandroid.datos.RepositorioFavoritos
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.inicio.PantallaInicio
import com.example.practicafinalandroid.ui.laboratorio.rutaLaboratorio
import com.example.practicafinalandroid.ui.mezclas.PantallaDetalleMezcla
import com.example.practicafinalandroid.ui.perfil.PantallaPerfil
import com.example.practicafinalandroid.ui.recetario.RUTA_RECETARIO
import com.example.practicafinalandroid.ui.recetario.destinosRecetario

private const val RUTA_ACCESO = "acceso"
private const val RUTA_REGISTRO = "registro"
private const val RUTA_INICIO = "inicio"
private const val RUTA_DETALLE = "detalle"
private const val ARG_ID_MEZCLA = "idMezcla"
private const val RUTA_PERFIL = "perfil"

@Composable
fun FlujoAcceso(
    modelo: AccesoViewModel,
    modoTema: ModoTema,
    alCambiarTema: (ModoTema) -> Unit
) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val correoUsuario = estado.correoUsuario
    val idUsuario = estado.idUsuario

    if (correoUsuario != null && idUsuario != null) {
        key(idUsuario) {
            FlujoConSesion(correoUsuario, idUsuario, modoTema, alCambiarTema, modelo::cerrarSesion)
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
private fun FlujoConSesion(
    correoUsuario: String,
    idUsuario: String,
    modoTema: ModoTema,
    alCambiarTema: (ModoTema) -> Unit,
    alCerrarSesion: () -> Unit
) {
    val navegacion = rememberNavController()
    val contexto = LocalContext.current
    val favoritos = remember(contexto) { RepositorioFavoritos(contexto) }
    val flujoFavoritas = remember(idUsuario, favoritos) { favoritos.observarFavoritas(idUsuario) }
    val idsFavoritas by flujoFavoritas.collectAsStateWithLifecycle(initialValue = emptySet())
    val entradaActual by navegacion.currentBackStackEntryAsState()
    val seccionActual = SeccionPrincipal.entries.firstOrNull { it.ruta == entradaActual?.destination?.route }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (seccionActual != null) {
                BarraSecciones(seccionActual) { seccion ->
                    if (seccion != seccionActual) {
                        navegacion.navigate(seccion.ruta) {
                            popUpTo(RUTA_INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    ) { relleno ->
        val abrirDetalle: (String) -> Unit = { idMezcla ->
            navegacion.navigate("$RUTA_DETALLE/${Uri.encode(idMezcla)}") { launchSingleTop = true }
        }
        NavHost(
            navController = navegacion,
            startDestination = RUTA_INICIO,
            modifier = Modifier.padding(relleno).consumeWindowInsets(relleno)
        ) {
            composable(RUTA_INICIO) {
                PantallaInicio(
                    correo = correoUsuario,
                    alCerrarSesion = alCerrarSesion,
                    alAbrirMezcla = abrirDetalle
                )
            }
            destinosRecetario(
                navegacion = navegacion,
                idUsuario = idUsuario,
                favoritas = { mezclasComunidad.filter { it.id in idsFavoritas } },
                alAbrirFavorita = abrirDetalle,
                alVolver = { navegacion.popBackStack(RUTA_INICIO, false) }
            )
            composable(RUTA_PERFIL) {
                PantallaPerfil(
                    correo = correoUsuario,
                    modoTema = modoTema,
                    alCambiarTema = alCambiarTema,
                    alVolver = { navegacion.popBackStack(RUTA_INICIO, false) },
                    alCerrarSesion = alCerrarSesion
                )
            }
            composable(
                route = "$RUTA_DETALLE/{$ARG_ID_MEZCLA}",
                arguments = listOf(navArgument(ARG_ID_MEZCLA) { type = NavType.StringType })
            ) { entrada ->
                val idMezcla = entrada.arguments?.getString(ARG_ID_MEZCLA)
                val mezcla = mezclasComunidad.firstOrNull { it.id == idMezcla }
                val esFavorita = mezcla != null && mezcla.id in idsFavoritas
                PantallaDetalleMezcla(
                    mezcla = mezcla,
                    esFavorita = esFavorita,
                    alVolver = { navegacion.popBackStack() },
                    alCambiarFavorita = {
                        if (mezcla != null) favoritos.guardar(idUsuario, mezcla.id, !esFavorita)
                    },
                    alAbrirLaboratorio = {
                        if (mezcla != null) {
                            navegacion.navigate(rutaLaboratorio(esPropia = false, idMezcla = mezcla.id)) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    }
}

private enum class SeccionPrincipal(val ruta: String, @StringRes val nombre: Int, val icono: ImageVector) {
    INICIO(RUTA_INICIO, R.string.navegacion_inicio, Icons.Filled.Home),
    RECETARIO(RUTA_RECETARIO, R.string.navegacion_recetario, Icons.Filled.Favorite),
    PERFIL(RUTA_PERFIL, R.string.navegacion_perfil, Icons.Filled.Person)
}

@Composable
private fun BarraSecciones(actual: SeccionPrincipal, alElegir: (SeccionPrincipal) -> Unit) {
    val colores = MaterialTheme.colorScheme
    NavigationBar(containerColor = colores.surface) {
        SeccionPrincipal.entries.forEach { seccion ->
            NavigationBarItem(
                selected = seccion == actual,
                onClick = { alElegir(seccion) },
                icon = { Icon(seccion.icono, contentDescription = null) },
                label = { Text(stringResource(seccion.nombre)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = colores.primaryContainer,
                    selectedIconColor = colores.onPrimaryContainer,
                    selectedTextColor = colores.primary
                )
            )
        }
    }
}
