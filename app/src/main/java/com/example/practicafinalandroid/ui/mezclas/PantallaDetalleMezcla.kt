package com.example.practicafinalandroid.ui.mezclas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.MezclaComunidad
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleMezcla(
    mezcla: MezclaComunidad?,
    esFavorita: Boolean,
    alVolver: () -> Unit,
    alCambiarFavorita: () -> Unit,
    alAbrirLaboratorio: () -> Unit
) {
    var productoSeleccionado by remember(mezcla?.id) { mutableStateOf<ProductoShisha?>(null) }
    val colores = MaterialTheme.colorScheme
    val recursos = LocalContext.current.resources

    productoSeleccionado?.let { producto ->
        FotoAmpliada(producto, alCerrar = { productoSeleccionado = null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detalle_titulo)) },
                navigationIcon = {
                    TextButton(onClick = alVolver, modifier = Modifier.padding(start = 4.dp)) {
                        Text(stringResource(R.string.detalle_volver))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colores.background)
            )
        },
        containerColor = colores.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { relleno ->
        Box(
            modifier = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno),
            contentAlignment = Alignment.TopCenter
        ) {
            if (mezcla == null) {
                Text(
                    text = stringResource(R.string.detalle_no_encontrada),
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(mezcla.nombre),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = mezcla.perfiles.joinToString(" · ") { recursos.getString(it.nombre) },
                            style = MaterialTheme.typography.labelLarge,
                            color = colores.onSurfaceVariant
                        )
                    }
                    BarraProporciones(mezcla.sabores, alto = 12.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.detalle_ingredientes),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { heading() }
                        )
                        IngredientesMezcla(mezcla.sabores, tamanoFoto = 72.dp) { producto ->
                            productoSeleccionado = producto
                        }
                    }
                    Button(onClick = alCambiarFavorita, modifier = Modifier.fillMaxWidth()) {
                        val etiqueta = if (esFavorita) {
                            R.string.detalle_quitar_favorita
                        } else {
                            R.string.detalle_guardar_favorita
                        }
                        Text(stringResource(etiqueta))
                    }
                    OutlinedButton(onClick = alAbrirLaboratorio, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.laboratorio_abrir))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaDetalle() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaDetalleMezcla(
            mezcla = mezclasComunidad[1],
            esFavorita = false,
            alVolver = {},
            alCambiarFavorita = {},
            alAbrirLaboratorio = {}
        )
    }
}
