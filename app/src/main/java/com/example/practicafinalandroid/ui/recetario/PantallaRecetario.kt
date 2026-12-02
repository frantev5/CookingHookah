package com.example.practicafinalandroid.ui.recetario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.MezclaComunidad
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.mezclas.FotoAmpliada
import com.example.practicafinalandroid.ui.mezclas.TarjetaMezcla
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecetario(
    mezclas: List<MezclaComunidad>,
    alAbrirMezcla: (String) -> Unit,
    alVolver: () -> Unit
) {
    var productoSeleccionado by remember { mutableStateOf<ProductoShisha?>(null) }
    val colores = MaterialTheme.colorScheme

    productoSeleccionado?.let { producto ->
        FotoAmpliada(producto, alCerrar = { productoSeleccionado = null })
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
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (mezclas.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.recetario_vacio_titulo),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Text(
                                    text = stringResource(R.string.recetario_vacio_descripcion),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colores.onSurfaceVariant
                                )
                                Button(onClick = alVolver) {
                                    Text(stringResource(R.string.recetario_explorar))
                                }
                            }
                        }
                    }
                } else {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.recetario_resultados,
                                    mezclas.size,
                                    mezclas.size
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics {
                                    heading()
                                    liveRegion = LiveRegionMode.Polite
                                }
                            )
                            Text(
                                text = stringResource(R.string.recetario_descripcion),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }
                    items(mezclas, key = { it.id }) { mezcla ->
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

@Preview(name = "Recetario vacío", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaRecetarioVacio() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaRecetario(mezclas = emptyList(), alAbrirMezcla = {}, alVolver = {})
    }
}

@Preview(name = "Recetario ancho oscuro", showBackground = true, widthDp = 800, heightDp = 720)
@Composable
private fun VistaPreviaRecetarioAncho() {
    TemaCookingHookah(temaOscuro = true) {
        PantallaRecetario(mezclas = mezclasComunidad.take(2), alAbrirMezcla = {}, alVolver = {})
    }
}
