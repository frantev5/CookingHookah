package com.example.practicafinalandroid.ui.laboratorio

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.recetario.ContenidoRecetario
import com.example.practicafinalandroid.ui.recetario.MensajeRecetario
import com.example.practicafinalandroid.ui.recetario.RUTA_RECETARIO
import com.example.practicafinalandroid.ui.recetario.modeloRecetario

private const val RUTA_LABORATORIO = "laboratorio"
private const val ARG_ORIGEN = "origen"
private const val ARG_ID_MEZCLA = "idMezcla"
private const val ORIGEN_COMUNIDAD = "comunidad"
private const val ORIGEN_PROPIA = "propia"

internal fun rutaLaboratorio(esPropia: Boolean, idMezcla: String): String {
    val origen = if (esPropia) ORIGEN_PROPIA else ORIGEN_COMUNIDAD
    return "$RUTA_LABORATORIO/${Uri.encode(origen)}/${Uri.encode(idMezcla)}"
}

internal fun NavGraphBuilder.destinoLaboratorio(navegacion: NavHostController, idUsuario: String) {
    composable(
        route = "$RUTA_LABORATORIO/{$ARG_ORIGEN}/{$ARG_ID_MEZCLA}",
        arguments = listOf(
            navArgument(ARG_ORIGEN) { type = NavType.StringType },
            navArgument(ARG_ID_MEZCLA) { type = NavType.StringType }
        )
    ) { entrada ->
        val origen = entrada.arguments?.getString(ARG_ORIGEN).orEmpty()
        val idMezcla = entrada.arguments?.getString(ARG_ID_MEZCLA).orEmpty()
        val volver: () -> Unit = { navegacion.popBackStack() }

        when {
            idMezcla.isBlank() -> MensajeRecetario(stringResource(R.string.detalle_no_encontrada), volver)
            origen == ORIGEN_COMUNIDAD -> {
                val mezcla = mezclasComunidad.firstOrNull { it.id == idMezcla }
                if (mezcla == null) {
                    MensajeRecetario(stringResource(R.string.detalle_no_encontrada), volver)
                } else {
                    PantallaLaboratorio(
                        nombre = stringResource(mezcla.nombre),
                        sabores = mezcla.sabores,
                        alVolver = volver,
                        contenidoFoto = { FotoLaboratorio(idUsuario, esPropia = false, idMezcla = idMezcla) }
                    )
                }
            }
            origen == ORIGEN_PROPIA -> {
                val entradaRecetario = remember(entrada, navegacion) {
                    try {
                        navegacion.getBackStackEntry(RUTA_RECETARIO)
                    } catch (_: IllegalArgumentException) {
                        entrada
                    }
                }
                val modelo = modeloRecetario(entradaRecetario, idUsuario)
                val estado by modelo.estado.collectAsStateWithLifecycle()
                ContenidoRecetario(estado, modelo::cargar, volver) {
                    val receta = estado.recetas.firstOrNull { it.id == idMezcla }
                    if (receta == null) {
                        MensajeRecetario(stringResource(R.string.recetas_inexistente), volver)
                    } else {
                        PantallaLaboratorio(
                            nombre = receta.nombre,
                            sabores = receta.sabores,
                            alVolver = volver,
                            contenidoFoto = { FotoLaboratorio(idUsuario, esPropia = true, idMezcla = idMezcla) }
                        )
                    }
                }
            }
            else -> MensajeRecetario(stringResource(R.string.detalle_no_encontrada), volver)
        }
    }
}
