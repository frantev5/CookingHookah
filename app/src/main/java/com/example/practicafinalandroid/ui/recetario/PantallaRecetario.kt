package com.example.practicafinalandroid.ui.recetario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.MezclaComunidad
import com.example.practicafinalandroid.datos.PerfilMezcla
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.RecetaPropia
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.mezclas.FotoAmpliada
import com.example.practicafinalandroid.ui.mezclas.TarjetaMezcla
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecetario(
    mezclas: List<MezclaComunidad>,
    alAbrirMezcla: (String) -> Unit,
    alVolver: () -> Unit,
    recetasPropias: List<RecetaPropia>,
    alCrearMezcla: () -> Unit,
    alEditarMezcla: (String) -> Unit,
    alEliminarMezcla: (String) -> Unit,
    alAbrirLaboratorio: (String) -> Unit
) {
    var productoSeleccionado by remember { mutableStateOf<ProductoShisha?>(null) }
    var idParaEliminar by rememberSaveable { mutableStateOf<String?>(null) }
    val colores = MaterialTheme.colorScheme
    val recetaParaEliminar = recetasPropias.firstOrNull { it.id == idParaEliminar }

    productoSeleccionado?.let { producto ->
        FotoAmpliada(producto, alCerrar = { productoSeleccionado = null })
    }

    recetaParaEliminar?.let { receta ->
        AlertDialog(
            onDismissRequest = { idParaEliminar = null },
            title = { Text(stringResource(R.string.recetario_eliminar_titulo)) },
            text = { Text(stringResource(R.string.recetario_eliminar_descripcion, receta.nombre)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        idParaEliminar = null
                        alEliminarMezcla(receta.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colores.error)
                ) {
                    Text(stringResource(R.string.recetario_eliminar))
                }
            },
            dismissButton = {
                TextButton(onClick = { idParaEliminar = null }) {
                    Text(stringResource(R.string.recetario_cancelar))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.recetario_titulo)) },
                navigationIcon = {
                    TextButton(onClick = alVolver, modifier = Modifier.padding(start = 4.dp)) {
                        Text(stringResource(R.string.recetario_volver))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colores.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = alCrearMezcla) {
                Text(stringResource(R.string.recetario_nueva_mezcla))
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colores.background
    ) { relleno ->
        Box(
            modifier = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 288.dp),
                modifier = Modifier.widthIn(max = 1024.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "titulo_propias", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.recetario_propias_titulo),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                if (recetasPropias.isEmpty()) {
                    item(key = "propias_vacio", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = stringResource(R.string.recetario_propias_vacio),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colores.onSurfaceVariant
                        )
                    }
                } else {
                    items(recetasPropias, key = { "propia:${it.id}" }) { receta ->
                        TarjetaRecetaPropia(
                            receta = receta,
                            alEditar = { alEditarMezcla(receta.id) },
                            alEliminar = { idParaEliminar = receta.id },
                            alAbrirLaboratorio = { alAbrirLaboratorio(receta.id) }
                        )
                    }
                }

                item(key = "titulo_favoritas", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = if (mezclas.isEmpty()) {
                            stringResource(R.string.recetario_vacio_titulo)
                        } else {
                            pluralStringResource(R.plurals.recetario_resultados, mezclas.size, mezclas.size)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp).semantics {
                            heading()
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                }
                if (mezclas.isEmpty()) {
                    item(key = "favoritas_vacio", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = stringResource(R.string.recetario_vacio_descripcion),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colores.onSurfaceVariant
                            )
                            OutlinedButton(onClick = alVolver) {
                                Text(stringResource(R.string.recetario_explorar))
                            }
                        }
                    }
                } else {
                    items(mezclas, key = { "favorita:${it.id}" }) { mezcla ->
                        TarjetaMezcla(
                            mezcla = mezcla,
                            alAbrir = { alAbrirMezcla(mezcla.id) },
                            alVerProducto = { productoSeleccionado = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRecetaPropia(
    receta: RecetaPropia,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
    alAbrirLaboratorio: () -> Unit
) {
    val recursos = LocalContext.current.resources
    val resumen = receta.sabores.joinToString(" · ") { sabor ->
        recursos.getString(
            R.string.recetario_sabor_resumen,
            sabor.porcentaje,
            sabor.producto.marca,
            sabor.producto.nombre
        )
    }
    val perfiles = receta.perfiles.joinToString(" · ") { recursos.getString(it.nombre) }
    val editarNombre = stringResource(R.string.recetario_editar_nombre, receta.nombre)
    val eliminarNombre = stringResource(R.string.recetario_eliminar_nombre, receta.nombre)
    val laboratorioNombre = stringResource(R.string.laboratorio_abrir_nombre, receta.nombre)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = receta.nombre,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            if (perfiles.isNotEmpty()) {
                Text(
                    text = perfiles,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = resumen,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = alAbrirLaboratorio,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = laboratorioNombre }
            ) {
                Text(stringResource(R.string.laboratorio_abrir))
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = alEditar,
                    modifier = Modifier.weight(1f).semantics { contentDescription = editarNombre }
                ) {
                    Text(stringResource(R.string.recetario_editar))
                }
                TextButton(
                    onClick = alEliminar,
                    modifier = Modifier.weight(1f).semantics { contentDescription = eliminarNombre },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.recetario_eliminar))
                }
            }
        }
    }
}

@Preview(name = "Recetario vacío", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaRecetarioVacio() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaRecetario(
            mezclas = emptyList(),
            alAbrirMezcla = {},
            alVolver = {},
            recetasPropias = emptyList(),
            alCrearMezcla = {},
            alEditarMezcla = {},
            alEliminarMezcla = {},
            alAbrirLaboratorio = {}
        )
    }
}

@Preview(name = "Recetario ancho oscuro", showBackground = true, widthDp = 800, heightDp = 900)
@Composable
private fun VistaPreviaRecetarioAncho() {
    TemaCookingHookah(temaOscuro = true) {
        PantallaRecetario(
            mezclas = mezclasComunidad.take(2),
            alAbrirMezcla = {},
            alVolver = {},
            recetasPropias = listOf(
                RecetaPropia(
                    id = "vista_previa",
                    nombre = "Mi mezcla fresca",
                    perfiles = listOf(PerfilMezcla.FRESCA),
                    sabores = mezclasComunidad.first().sabores
                )
            ),
            alCrearMezcla = {},
            alEditarMezcla = {},
            alEliminarMezcla = {},
            alAbrirLaboratorio = {}
        )
    }
}
