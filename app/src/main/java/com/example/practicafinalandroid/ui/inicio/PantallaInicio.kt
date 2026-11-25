package com.example.practicafinalandroid.ui.inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.MezclaComunidad
import com.example.practicafinalandroid.datos.PerfilMezcla
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import java.text.Normalizer
import java.util.Locale

private val separadoresBusqueda = Regex("[^\\p{L}\\p{N}]+")

@Composable
fun PantallaInicio(correo: String, alCerrarSesion: () -> Unit) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var perfilElegido by rememberSaveable { mutableStateOf<PerfilMezcla?>(null) }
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
                modifier = Modifier.widthIn(max = 1024.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                items(mezclasVisibles, key = { it.nombre }) { mezcla ->
                    TarjetaMezcla(mezcla) { producto ->
                        foco.clearFocus()
                        productoSeleccionado = producto
                    }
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

@Composable
private fun TarjetaMezcla(mezcla: MezclaComunidad, alVerProducto: (ProductoShisha) -> Unit) {
    val colores = MaterialTheme.colorScheme
    val coloresSabores = listOf(colores.primary, colores.tertiary, colores.onSurfaceVariant)
    val recursos = LocalContext.current.resources

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colores.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colores.outline.copy(alpha = 0.42f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(mezcla.nombre),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = mezcla.perfiles.joinToString(" · ") { recursos.getString(it.nombre) },
                    style = MaterialTheme.typography.labelLarge,
                    color = colores.onSurfaceVariant
                )
            }
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)) {
                mezcla.sabores.forEachIndexed { i, sabor ->
                    Box(
                        modifier = Modifier
                            .weight(sabor.porcentaje.toFloat())
                            .fillMaxHeight()
                            .background(coloresSabores[i % coloresSabores.size])
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                mezcla.sabores.forEachIndexed { i, sabor ->
                    val producto = sabor.producto
                    val descripcionFoto = stringResource(
                        R.string.inicio_ampliar_foto,
                        producto.marca,
                        producto.nombre
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { alVerProducto(producto) },
                            modifier = Modifier
                                .size(56.dp)
                                .semantics { contentDescription = descripcionFoto },
                            color = colores.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            FotoProducto(producto, Modifier.padding(4.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = producto.nombre,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = producto.marca,
                                style = MaterialTheme.typography.bodySmall,
                                color = colores.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.inicio_porcentaje, sabor.porcentaje),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Box(
                                modifier = Modifier.size(8.dp)
                                    .background(coloresSabores[i % coloresSabores.size], CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FotoProducto(producto: ProductoShisha, modifier: Modifier) {
    val imagenAlternativa = painterResource(R.drawable.ic_imagen_producto)
    AsyncImage(
        model = producto.urlImagen,
        contentDescription = null,
        modifier = modifier,
        placeholder = imagenAlternativa,
        error = imagenAlternativa,
        contentScale = ContentScale.Inside
    )
}

@Composable
private fun FotoAmpliada(producto: ProductoShisha, alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(producto.nombre) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(producto.marca, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FotoProducto(producto, Modifier.fillMaxWidth().height(200.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = alCerrar) {
                Text(stringResource(R.string.inicio_cerrar_foto))
            }
        }
    )
}

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
        .replace(separadoresBusqueda, "")
        .lowercase(Locale.ROOT)

@Preview(name = "Inicio claro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaInicio() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaInicio(correo = "ejemplo@example.com", alCerrarSesion = {})
    }
}

@Preview(name = "Inicio ancho oscuro", showBackground = true, widthDp = 800, heightDp = 720)
@Composable
private fun VistaPreviaInicioAncho() {
    TemaCookingHookah(temaOscuro = true) {
        PantallaInicio(correo = "ejemplo@example.com", alCerrarSesion = {})
    }
}
