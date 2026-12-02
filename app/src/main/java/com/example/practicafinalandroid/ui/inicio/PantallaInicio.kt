package com.example.practicafinalandroid.ui.inicio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.PerfilMezcla
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.datos.recomendarMezclas
import com.example.practicafinalandroid.ui.mezclas.FotoAmpliada
import com.example.practicafinalandroid.ui.mezclas.TarjetaMezcla
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import java.text.Normalizer
import java.util.Locale

private val separadoresBusqueda = Regex("[^\\p{L}\\p{N}]+")

private val guardadoPerfilesRecomendador = listSaver<Set<PerfilMezcla>, String>(
    save = { perfiles -> perfiles.map { it.name } },
    restore = { nombres -> PerfilMezcla.entries.filter { it.name in nombres }.toSet() }
)

@Composable
fun PantallaInicio(
    correo: String,
    alCerrarSesion: () -> Unit,
    alAbrirMezcla: (String) -> Unit
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var perfilElegido by rememberSaveable { mutableStateOf<PerfilMezcla?>(null) }
    var modoRecomendador by rememberSaveable { mutableStateOf(false) }
    var perfilesRecomendador by rememberSaveable(stateSaver = guardadoPerfilesRecomendador) {
        mutableStateOf(emptySet<PerfilMezcla>())
    }
    val estadoCatalogo = rememberLazyGridState()
    val estadoRecomendador = rememberLazyGridState()
    var productoSeleccionado by remember { mutableStateOf<ProductoShisha?>(null) }
    val recursos = LocalContext.current.resources
    val consulta = normalizar(busqueda)
    val mezclasVisibles = mezclasComunidad.filter { mezcla ->
        val coincidePerfil = perfilElegido == null || perfilElegido in mezcla.perfiles
        val coincideBusqueda = consulta.isEmpty() ||
            normalizar(recursos.getString(mezcla.nombre)).contains(consulta) ||
            mezcla.sabores.any { sabor ->
                val producto = sabor.producto
                normalizar("${producto.marca} ${producto.nombre}").contains(consulta)
            }

        coincidePerfil && coincideBusqueda
    }
    val foco = LocalFocusManager.current
    val recomendaciones = recomendarMezclas(mezclasComunidad, perfilesRecomendador)

    BackHandler(enabled = modoRecomendador) { modoRecomendador = false }

    productoSeleccionado?.let { producto ->
        FotoAmpliada(producto, alCerrar = { productoSeleccionado = null })
    }

    Scaffold(
        topBar = { BarraInicio(correo, alCerrarSesion) },
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { relleno ->
        Box(
            modifier = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 288.dp),
                state = if (modoRecomendador) estadoRecomendador else estadoCatalogo,
                modifier = Modifier.widthIn(max = 1024.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (modoRecomendador) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { modoRecomendador = false }) {
                                Text(stringResource(R.string.recomendador_volver_catalogo))
                            }
                            Text(
                                text = stringResource(R.string.recomendador_titulo),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = stringResource(R.string.recomendador_descripcion),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SeleccionDePerfiles(perfilesRecomendador) { perfiles ->
                            perfilesRecomendador = perfiles
                        }
                    }
                    if (perfilesRecomendador.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = stringResource(R.string.recomendador_sin_seleccion),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    } else {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.recomendador_resultados,
                                    recomendaciones.size,
                                    recomendaciones.size
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.semantics {
                                    heading()
                                    liveRegion = LiveRegionMode.Polite
                                }
                            )
                        }
                        if (recomendaciones.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = stringResource(R.string.recomendador_sin_resultados),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.inicio_titulo),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = stringResource(R.string.inicio_descripcion),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    foco.clearFocus()
                                    estadoRecomendador.requestScrollToItem(0)
                                    modoRecomendador = true
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.recomendador_abrir))
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = busqueda,
                                onValueChange = { busqueda = it },
                                label = { Text(stringResource(R.string.inicio_buscar)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
                                trailingIcon = if (busqueda.isEmpty()) null else {
                                    { TextButton(onClick = { busqueda = "" }) {
                                        Text(stringResource(R.string.inicio_borrar_busqueda))
                                    } }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            FiltrosDeSabor(perfilElegido) { perfil ->
                                foco.clearFocus()
                                perfilElegido = perfil
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.inicio_resultados,
                                mezclasVisibles.size,
                                mezclasVisibles.size
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.semantics {
                                heading()
                                liveRegion = LiveRegionMode.Polite
                            }
                        )
                    }
                    if (mezclasVisibles.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.inicio_sin_resultados),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                TextButton(
                                    onClick = {
                                        foco.clearFocus()
                                        busqueda = ""
                                        perfilElegido = null
                                    }
                                ) {
                                    Text(stringResource(R.string.inicio_ver_todas))
                                }
                            }
                        }
                    }
                }
                items(if (modoRecomendador) recomendaciones else mezclasVisibles, key = { it.id }) { mezcla ->
                    TarjetaMezcla(
                        mezcla = mezcla,
                        alAbrir = {
                            foco.clearFocus()
                            alAbrirMezcla(mezcla.id)
                        },
                        alVerProducto = { producto ->
                            foco.clearFocus()
                            productoSeleccionado = producto
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraInicio(correo: String, alCerrarSesion: () -> Unit) {
    var menuAbierto by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        actions = {
            Box(modifier = Modifier.padding(end = 8.dp)) {
                TextButton(
                    onClick = { menuAbierto = true },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.inicio_cuenta))
                }
                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false },
                    modifier = Modifier.widthIn(max = 280.dp)
                ) {
                    Text(
                        text = correo,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sesion_cerrar)) },
                        onClick = {
                            menuAbierto = false
                            alCerrarSesion()
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltrosDeSabor(perfilElegido: PerfilMezcla?, alElegir: (PerfilMezcla?) -> Unit) {
    val perfiles = listOf(null) + PerfilMezcla.entries
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        perfiles.forEach { perfil ->
            FilterChip(
                selected = perfilElegido == perfil,
                onClick = { alElegir(perfil) },
                label = { Text(stringResource(perfil?.filtro ?: R.string.filtro_todas)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeleccionDePerfiles(
    perfilesElegidos: Set<PerfilMezcla>,
    alCambiar: (Set<PerfilMezcla>) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PerfilMezcla.entries.forEach { perfil ->
                FilterChip(
                    selected = perfil in perfilesElegidos,
                    onClick = {
                        alCambiar(if (perfil in perfilesElegidos) {
                            perfilesElegidos - perfil
                        } else {
                            perfilesElegidos + perfil
                        })
                    },
                    label = { Text(stringResource(perfil.nombre)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
        if (perfilesElegidos.isNotEmpty()) {
            TextButton(onClick = { alCambiar(emptySet()) }) {
                Text(stringResource(R.string.recomendador_limpiar))
            }
        }
    }
}

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
        .replace(separadoresBusqueda, "")
        .lowercase(Locale.ROOT)

@Preview(name = "Inicio claro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaInicio() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaInicio(correo = "ejemplo@example.com", alCerrarSesion = {}, alAbrirMezcla = {})
    }
}

@Preview(name = "Inicio ancho oscuro", showBackground = true, widthDp = 800, heightDp = 720)
@Composable
private fun VistaPreviaInicioAncho() {
    TemaCookingHookah(temaOscuro = true) {
        PantallaInicio(correo = "ejemplo@example.com", alCerrarSesion = {}, alAbrirMezcla = {})
    }
}
