package com.example.practicafinalandroid.ui.mezclas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.ProductoShisha
import com.example.practicafinalandroid.datos.SaborMezcla

@Composable
private fun coloresDeSabores() = with(MaterialTheme.colorScheme) {
    listOf(primary, tertiary, onSurfaceVariant)
}

@Composable
internal fun BarraProporciones(sabores: List<SaborMezcla>, alto: Dp = 8.dp) {
    val colores = coloresDeSabores()
    Row(modifier = Modifier.fillMaxWidth().height(alto).clip(CircleShape)) {
        sabores.forEachIndexed { indice, sabor ->
            Box(
                modifier = Modifier
                    .weight(sabor.porcentaje.toFloat())
                    .fillMaxHeight()
                    .background(colores[indice % colores.size])
            )
        }
    }
}

@Composable
internal fun IngredientesMezcla(
    sabores: List<SaborMezcla>,
    tamanoFoto: Dp = 56.dp,
    alVerProducto: (ProductoShisha) -> Unit
) {
    val colores = coloresDeSabores()
    val esquema = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        sabores.forEachIndexed { indice, sabor ->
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
                        .size(tamanoFoto)
                        .semantics { contentDescription = descripcionFoto },
                    color = esquema.surfaceVariant,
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
                        color = esquema.onSurfaceVariant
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
                            .background(colores[indice % colores.size], CircleShape)
                    )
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
internal fun FotoAmpliada(producto: ProductoShisha, alCerrar: () -> Unit) {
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
