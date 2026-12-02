package com.example.practicafinalandroid.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.PerfilMezcla
import com.example.practicafinalandroid.datos.RecetaPropia
import com.example.practicafinalandroid.datos.SaborMezcla
import com.example.practicafinalandroid.datos.productosCatalogo
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

private val productosPorMarca = productosCatalogo.withIndex()
    .sortedWith(compareBy({ it.value.marca }, { it.value.nombre }))

private data class IngredienteBorrador(
    val idFila: Int,
    val indiceProducto: Int = -1,
    val porcentaje: String = ""
)

private val guardadoIngredientes = listSaver<List<IngredienteBorrador>, String>(
    save = { ingredientes ->
        ingredientes.flatMap { listOf(it.idFila.toString(), it.indiceProducto.toString(), it.porcentaje) }
    },
    restore = { valores ->
        valores.chunked(3).map { IngredienteBorrador(it[0].toInt(), it[1].toInt(), it[2]) }
    }
)

private val guardadoPerfiles = listSaver<List<PerfilMezcla>, String>(
    save = { perfiles -> perfiles.map { it.name } },
    restore = { nombres ->
        nombres.mapNotNull { nombre -> PerfilMezcla.entries.firstOrNull { it.name == nombre } }
    }
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaEditorMezcla(
    recetaInicial: RecetaPropia?,
    guardando: Boolean,
    errorGuardado: String?,
    alGuardar: (String, List<PerfilMezcla>, List<SaborMezcla>) -> Unit,
    alVolver: () -> Unit
) {
    var nombre by rememberSaveable(recetaInicial?.id) { mutableStateOf(recetaInicial?.nombre.orEmpty()) }
    var perfilesElegidos by rememberSaveable(recetaInicial?.id, stateSaver = guardadoPerfiles) {
        mutableStateOf(recetaInicial?.perfiles.orEmpty())
    }
    var ingredientes by rememberSaveable(recetaInicial?.id, stateSaver = guardadoIngredientes) {
        mutableStateOf(
            recetaInicial?.sabores?.mapIndexed { indice, sabor ->
                IngredienteBorrador(
                    idFila = indice,
                    indiceProducto = productosCatalogo.indexOfFirst {
                        it.marca == sabor.producto.marca && it.nombre == sabor.producto.nombre
                    },
                    porcentaje = sabor.porcentaje.toString()
                )
            } ?: listOf(IngredienteBorrador(0), IngredienteBorrador(1))
        )
    }
    var formularioEnviado by rememberSaveable(recetaInicial?.id) { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    val colores = MaterialTheme.colorScheme
    val total = ingredientes.sumOf { it.porcentaje.toIntOrNull() ?: 0 }
    val productosElegidos = ingredientes.map { it.indiceProducto }
    val productosValidos = productosElegidos.all { it in productosCatalogo.indices } &&
        productosElegidos.distinct().size == ingredientes.size
    val porcentajesValidos = ingredientes.all { (it.porcentaje.toIntOrNull() ?: 0) in 1..100 }
    val formularioValido = nombre.isNotBlank() && perfilesElegidos.isNotEmpty() &&
        ingredientes.size in 2..4 && productosValidos && porcentajesValidos && total == 100
    val errorFormulario = when {
        nombre.isBlank() -> R.string.editor_error_nombre
        perfilesElegidos.isEmpty() -> R.string.editor_error_perfiles
        ingredientes.size !in 2..4 -> R.string.editor_error_cantidad
        productosElegidos.any { it !in productosCatalogo.indices } -> R.string.editor_error_producto
        productosElegidos.distinct().size != ingredientes.size -> R.string.editor_error_duplicado
        !porcentajesValidos -> R.string.editor_error_porcentaje
        total != 100 -> R.string.editor_error_total
        else -> null
    }

    BackHandler { if (!guardando) alVolver() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (recetaInicial == null) {
                        R.string.editor_crear_titulo
                    } else {
                        R.string.editor_editar_titulo
                    }))
                },
                navigationIcon = {
                    TextButton(
                        onClick = alVolver,
                        enabled = !guardando,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(stringResource(R.string.editor_volver))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colores.background)
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colores.background
    ) { relleno ->
        Box(
            modifier = Modifier.fillMaxSize().padding(relleno)
                .consumeWindowInsets(relleno).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()
                    .verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = stringResource(R.string.editor_descripcion),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colores.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.editor_nombre)) },
                    singleLine = true,
                    enabled = !guardando,
                    isError = formularioEnviado && nombre.isBlank(),
                    supportingText = if (formularioEnviado && nombre.isBlank()) {
                        { Text(stringResource(R.string.editor_error_nombre)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.editor_perfiles),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PerfilMezcla.entries.forEach { perfil ->
                            FilterChip(
                                selected = perfil in perfilesElegidos,
                                enabled = !guardando,
                                onClick = {
                                    perfilesElegidos = if (perfil in perfilesElegidos) {
                                        perfilesElegidos - perfil
                                    } else {
                                        perfilesElegidos + perfil
                                    }
                                },
                                label = { Text(stringResource(perfil.nombre)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colores.primaryContainer,
                                    selectedLabelColor = colores.onPrimaryContainer
                                )
                            )
                        }
                    }
                    if (formularioEnviado && perfilesElegidos.isEmpty()) {
                        Text(stringResource(R.string.editor_error_perfiles), color = colores.error)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.editor_ingredientes),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.editor_ingredientes_ayuda),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colores.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (total == 100) colores.primaryContainer else colores.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.editor_total, total),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val reparto = when {
                            total < 100 -> stringResource(R.string.editor_pendiente, 100 - total)
                            total > 100 -> stringResource(R.string.editor_sobrante, total - 100)
                            else -> stringResource(R.string.editor_total_correcto)
                        }
                        Text(
                            text = reparto,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (formularioEnviado && total != 100) colores.error else colores.onSurface
                        )
                    }
                }
                ingredientes.forEachIndexed { indice, ingrediente ->
                    key(ingrediente.idFila) {
                        CampoIngrediente(
                            numero = indice + 1,
                            ingrediente = ingrediente,
                            productosOcupados = productosElegidos.filterIndexed { posicion, _ ->
                                posicion != indice
                            }.toSet(),
                            mostrarErrores = formularioEnviado,
                            habilitado = !guardando,
                            sePuedeQuitar = ingredientes.size > 2,
                            alElegirProducto = { producto ->
                                ingredientes = ingredientes.mapIndexed { posicion, anterior ->
                                    if (posicion == indice) anterior.copy(indiceProducto = producto) else anterior
                                }
                            },
                            alCambiarPorcentaje = { porcentaje ->
                                ingredientes = ingredientes.mapIndexed { posicion, anterior ->
                                    if (posicion == indice) anterior.copy(porcentaje = porcentaje) else anterior
                                }
                            },
                            alQuitar = {
                                foco.clearFocus()
                                ingredientes = ingredientes.filterIndexed { posicion, _ -> posicion != indice }
                            }
                        )
                    }
                }
                if (formularioEnviado && ingredientes.size !in 2..4) {
                    Text(stringResource(R.string.editor_error_cantidad), color = colores.error)
                }
                OutlinedButton(
                    onClick = {
                        foco.clearFocus()
                        val idFila = (ingredientes.maxOfOrNull { it.idFila } ?: -1) + 1
                        ingredientes = ingredientes + IngredienteBorrador(idFila)
                    },
                    enabled = !guardando && ingredientes.size < 4,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.editor_anadir))
                }
                if (formularioEnviado && errorFormulario != null) {
                    Text(
                        text = stringResource(errorFormulario),
                        color = colores.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                if (!errorGuardado.isNullOrBlank()) {
                    Text(
                        text = errorGuardado,
                        color = colores.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                Button(
                    onClick = {
                        foco.clearFocus()
                        formularioEnviado = true
                        if (!guardando && formularioValido) {
                            alGuardar(
                                nombre.trim(),
                                perfilesElegidos,
                                ingredientes.map {
                                    SaborMezcla(productosCatalogo[it.indiceProducto], it.porcentaje.toInt())
                                }
                            )
                        }
                    },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    val texto = when {
                        guardando -> R.string.editor_guardando
                        recetaInicial != null -> R.string.editor_guardar_cambios
                        else -> R.string.editor_guardar
                    }
                    Text(stringResource(texto))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoIngrediente(
    numero: Int,
    ingrediente: IngredienteBorrador,
    productosOcupados: Set<Int>,
    mostrarErrores: Boolean,
    habilitado: Boolean,
    sePuedeQuitar: Boolean,
    alElegirProducto: (Int) -> Unit,
    alCambiarPorcentaje: (String) -> Unit,
    alQuitar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val foco = LocalFocusManager.current
    val colores = MaterialTheme.colorScheme
    val producto = productosCatalogo.getOrNull(ingrediente.indiceProducto)
    val duplicado = ingrediente.indiceProducto in productosOcupados
    val errorProducto = mostrarErrores && (producto == null || duplicado)
    val errorPorcentaje = mostrarErrores && (ingrediente.porcentaje.toIntOrNull() ?: 0) !in 1..100
    val descripcionQuitar = stringResource(R.string.editor_quitar_descripcion, numero)

    Surface(
        color = colores.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colores.outline.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.editor_ingrediente, numero),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = alQuitar,
                    enabled = habilitado && sePuedeQuitar,
                    modifier = Modifier.semantics { contentDescription = descripcionQuitar }
                ) {
                    Text(stringResource(R.string.editor_quitar))
                }
            }
            ExposedDropdownMenuBox(
                expanded = menuAbierto && habilitado,
                onExpandedChange = { if (habilitado) menuAbierto = it }
            ) {
                OutlinedTextField(
                    value = if (producto == null) "" else stringResource(
                        R.string.editor_producto_completo, producto.marca, producto.nombre
                    ),
                    onValueChange = {},
                    readOnly = true,
                    enabled = habilitado,
                    singleLine = true,
                    label = { Text(stringResource(R.string.editor_producto, numero)) },
                    placeholder = { Text(stringResource(R.string.editor_seleccionar_producto)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuAbierto && habilitado) },
                    isError = errorProducto,
                    supportingText = if (errorProducto) {
                        { Text(stringResource(if (duplicado) {
                            R.string.editor_error_duplicado
                        } else {
                            R.string.editor_error_producto
                        })) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = habilitado)
                )
                ExposedDropdownMenu(
                    expanded = menuAbierto && habilitado,
                    onDismissRequest = { menuAbierto = false }
                ) {
                    productosPorMarca.forEach { (indice, productoCatalogo) ->
                        DropdownMenuItem(
                            enabled = indice !in productosOcupados,
                            text = {
                                Column {
                                    Text(productoCatalogo.nombre, fontWeight = FontWeight.SemiBold)
                                    Text(productoCatalogo.marca, style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            onClick = {
                                alElegirProducto(indice)
                                menuAbierto = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = ingrediente.porcentaje,
                onValueChange = { texto ->
                    alCambiarPorcentaje(texto.filter { it in '0'..'9' }.take(3))
                },
                enabled = habilitado,
                singleLine = true,
                label = { Text(stringResource(R.string.editor_porcentaje, numero)) },
                suffix = { Text(stringResource(R.string.editor_porcentaje_simbolo)) },
                isError = errorPorcentaje,
                supportingText = if (errorPorcentaje) {
                    { Text(stringResource(R.string.editor_error_porcentaje)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { foco.clearFocus() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Crear mezcla", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaEditorMezcla() {
    TemaCookingHookah(temaOscuro = false) {
        PantallaEditorMezcla(
            recetaInicial = null,
            guardando = false,
            errorGuardado = null,
            alGuardar = { _, _, _ -> },
            alVolver = {}
        )
    }
}
