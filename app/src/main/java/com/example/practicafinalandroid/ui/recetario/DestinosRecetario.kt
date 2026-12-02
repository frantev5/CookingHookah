package com.example.practicafinalandroid.ui.recetario

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.MezclaComunidad
import com.example.practicafinalandroid.datos.RecetaPropia
import com.example.practicafinalandroid.datos.RepositorioRecetasPropias
import com.example.practicafinalandroid.ui.editor.PantallaEditorMezcla
import com.example.practicafinalandroid.ui.laboratorio.destinoLaboratorio
import com.example.practicafinalandroid.ui.laboratorio.rutaLaboratorio
import java.util.UUID

internal const val RUTA_RECETARIO = "recetario"
private const val RUTA_EDITOR = "editor"
private const val ARG_RECETA = "receta"

internal fun NavGraphBuilder.destinosRecetario(
    navegacion: NavHostController,
    idUsuario: String,
    favoritas: () -> List<MezclaComunidad>,
    alAbrirFavorita: (String) -> Unit,
    alVolver: () -> Unit
) {
    composable(RUTA_RECETARIO) { entrada ->
        val modelo = modeloRecetario(entrada, idUsuario)
        val estado by modelo.estado.collectAsStateWithLifecycle()
        ContenidoRecetario(estado, modelo::cargar, alVolver) {
            PantallaRecetario(
                mezclas = favoritas(),
                alAbrirMezcla = alAbrirFavorita,
                alVolver = alVolver,
                recetasPropias = estado.recetas,
                alCrearMezcla = {
                    modelo.prepararEditor()
                    navegacion.navigate(RUTA_EDITOR) { launchSingleTop = true }
                },
                alEditarMezcla = { id ->
                    modelo.prepararEditor()
                    navegacion.navigate("$RUTA_EDITOR?$ARG_RECETA=${Uri.encode(id)}") { launchSingleTop = true }
                },
                alEliminarMezcla = modelo::eliminar,
                alAbrirLaboratorio = { id ->
                    navegacion.navigate(rutaLaboratorio(esPropia = true, idMezcla = id)) {
                        launchSingleTop = true
                    }
                }
            )
        }
        if (estado.errorAlEliminar) {
            AlertDialog(
                onDismissRequest = modelo::cerrarErrorDeBorrado,
                text = { Text(stringResource(R.string.recetas_error_eliminar)) },
                confirmButton = {
                    TextButton(onClick = modelo::cerrarErrorDeBorrado) {
                        Text(stringResource(R.string.inicio_cerrar_foto))
                    }
                }
            )
        }
    }

    composable(
        route = "$RUTA_EDITOR?$ARG_RECETA={$ARG_RECETA}",
        arguments = listOf(navArgument(ARG_RECETA) {
            type = NavType.StringType
            nullable = true
            defaultValue = null
        })
    ) { entrada ->
        val entradaRecetario = remember(entrada) { navegacion.getBackStackEntry(RUTA_RECETARIO) }
        val modelo = modeloRecetario(entradaRecetario, idUsuario)
        val estado by modelo.estado.collectAsStateWithLifecycle()
        val idExistente = entrada.arguments?.getString(ARG_RECETA)
        val idReceta = rememberSaveable { idExistente ?: UUID.randomUUID().toString() }
        val volver: () -> Unit = { navegacion.popBackStack() }

        LaunchedEffect(estado.guardado) {
            if (estado.guardado == Guardado.COMPLETADO) volver()
        }
        ContenidoRecetario(estado, modelo::cargar, volver) {
            val receta = estado.recetas.find { it.id == idReceta }
            if (idExistente != null && receta == null) {
                MensajeRecetario(stringResource(R.string.recetas_inexistente), volver)
            } else {
                PantallaEditorMezcla(
                    recetaInicial = receta,
                    guardando = estado.guardado == Guardado.EN_CURSO,
                    errorGuardado = if (estado.guardado == Guardado.ERROR) {
                        stringResource(R.string.recetas_error_guardar)
                    } else null,
                    alGuardar = { nombre, perfiles, sabores ->
                        modelo.guardar(RecetaPropia(idReceta, nombre, perfiles, sabores))
                    },
                    alVolver = volver
                )
            }
        }
    }

    destinoLaboratorio(navegacion, idUsuario)
}

@Composable
internal fun modeloRecetario(entrada: NavBackStackEntry, idUsuario: String): RecetarioViewModel {
    val contexto = LocalContext.current.applicationContext
    val fabrica = remember(contexto, idUsuario) {
        viewModelFactory {
            initializer { RecetarioViewModel(RepositorioRecetasPropias(contexto), idUsuario) }
        }
    }
    return viewModel(viewModelStoreOwner = entrada, key = idUsuario, factory = fabrica)
}

@Composable
internal fun ContenidoRecetario(
    estado: EstadoRecetario,
    alReintentar: () -> Unit,
    alVolver: () -> Unit,
    contenido: @Composable () -> Unit
) {
    when {
        estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        estado.errorLectura -> MensajeRecetario(stringResource(R.string.recetas_error_lectura), alVolver, alReintentar)
        else -> contenido()
    }
}

@Composable
internal fun MensajeRecetario(mensaje: String, alVolver: () -> Unit, alReintentar: (() -> Unit)? = null) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(mensaje)
            if (alReintentar != null) {
                Button(onClick = alReintentar) { Text(stringResource(R.string.recetas_reintentar)) }
            }
            TextButton(onClick = alVolver) { Text(stringResource(R.string.detalle_volver)) }
        }
    }
}
