package com.example.practicafinalandroid.ui.laboratorio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.SaborMezcla
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.ui.mezclas.FotoAmpliada
import com.example.practicafinalandroid.ui.mezclas.IngredientesMezcla
import com.example.practicafinalandroid.ui.mezclas.coloresDeSabores
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PantallaLaboratorio(
    nombre: String,
    sabores: List<SaborMezcla>,
    alVolver: () -> Unit,
    contenidoFoto: @Composable () -> Unit
) {
    var productoSeleccionado by remember(nombre, sabores) { mutableStateOf<ProductoShisha?>(null) }
    val colores = MaterialTheme.colorScheme
    val total = sabores.sumOf { it.porcentaje }
    val repartoValido = sabores.isNotEmpty() && sabores.all { it.porcentaje > 0 } && total == 100

    productoSeleccionado?.let { producto ->
        FotoAmpliada(producto, alCerrar = { productoSeleccionado = null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.laboratorio_titulo)) },
                navigationIcon = {
                    TextButton(onClick = alVolver, modifier = Modifier.padding(start = 4.dp)) {
                        Text(stringResource(R.string.laboratorio_volver))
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
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()
                    .verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = stringResource(R.string.laboratorio_proporciones),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (repartoValido) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            GraficoProporciones(nombre, sabores)
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.laboratorio_sin_datos),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colores.onSurfaceVariant
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.laboratorio_ingredientes),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    IngredientesMezcla(sabores, tamanoFoto = 64.dp) { producto ->
                        productoSeleccionado = producto
                    }
                }
                contenidoFoto()
            }
        }
    }
}

@Composable
private fun GraficoProporciones(nombre: String, sabores: List<SaborMezcla>) {
    val colores = coloresDeSabores()
    val recursos = LocalContext.current.resources
    val reparto = sabores.joinToString(". ") { sabor ->
        recursos.getString(
            R.string.laboratorio_reparto_sabor,
            sabor.producto.marca,
            sabor.producto.nombre,
            sabor.porcentaje
        )
    }
    val descripcion = stringResource(R.string.laboratorio_grafico_descripcion, nombre, reparto)

    Box(
        modifier = Modifier.size(232.dp).clearAndSetSemantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grosor = 28.dp.toPx()
            val lado = size.minDimension - grosor
            val origen = Offset((size.width - lado) / 2f, (size.height - lado) / 2f)
            var inicio = -90f
            sabores.forEachIndexed { indice, sabor ->
                val angulo = sabor.porcentaje * 3.6f
                drawArc(
                    color = colores[indice % colores.size],
                    startAngle = inicio,
                    sweepAngle = angulo,
                    useCenter = false,
                    topLeft = origen,
                    size = Size(lado, lado),
                    style = Stroke(width = grosor)
                )
                inicio += angulo
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.inicio_porcentaje, sabores.sumOf { it.porcentaje }),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.laboratorio_total),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Laboratorio claro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaLaboratorio() {
    val mezcla = mezclasComunidad[1]
    TemaCookingHookah(temaOscuro = false) {
        PantallaLaboratorio(stringResource(mezcla.nombre), mezcla.sabores, alVolver = {}, contenidoFoto = {})
    }
}

@Preview(name = "Laboratorio oscuro", showBackground = true, widthDp = 800, heightDp = 720)
@Composable
private fun VistaPreviaLaboratorioOscuro() {
    val mezcla = mezclasComunidad[1]
    TemaCookingHookah(temaOscuro = true) {
        PantallaLaboratorio(stringResource(mezcla.nombre), mezcla.sabores, alVolver = {}, contenidoFoto = {})
    }
}
