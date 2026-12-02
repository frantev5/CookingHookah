package com.example.practicafinalandroid.ui.perfil

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.ModoTema
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    correo: String,
    modoTema: ModoTema,
    alCambiarTema: (ModoTema) -> Unit,
    alVolver: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.perfil_titulo)) },
                navigationIcon = {
                    TextButton(onClick = alVolver, modifier = Modifier.padding(start = 4.dp)) {
                        Text(stringResource(R.string.perfil_volver))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { relleno ->
        Box(
            modifier = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.perfil_cuenta),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.perfil_correo),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SelectionContainer {
                            Text(text = correo, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    OutlinedButton(onClick = alCerrarSesion) {
                        Text(stringResource(R.string.perfil_cerrar_sesion))
                    }
                }

                HorizontalDivider()

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.perfil_apariencia),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.perfil_tema_descripcion),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.selectableGroup()) {
                            OpcionTema(
                                titulo = stringResource(R.string.perfil_tema_sistema),
                                descripcion = stringResource(R.string.perfil_tema_sistema_descripcion),
                                seleccionada = modoTema == ModoTema.SISTEMA,
                                alSeleccionar = { alCambiarTema(ModoTema.SISTEMA) }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            OpcionTema(
                                titulo = stringResource(R.string.perfil_tema_claro),
                                descripcion = stringResource(R.string.perfil_tema_claro_descripcion),
                                seleccionada = modoTema == ModoTema.CLARO,
                                alSeleccionar = { alCambiarTema(ModoTema.CLARO) }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            OpcionTema(
                                titulo = stringResource(R.string.perfil_tema_oscuro),
                                descripcion = stringResource(R.string.perfil_tema_oscuro_descripcion),
                                seleccionada = modoTema == ModoTema.OSCURO,
                                alSeleccionar = { alCambiarTema(ModoTema.OSCURO) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionTema(
    titulo: String,
    descripcion: String,
    seleccionada: Boolean,
    alSeleccionar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = seleccionada,
                onClick = alSeleccionar,
                role = Role.RadioButton
            )
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionada, onClick = null)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = titulo, style = MaterialTheme.typography.titleMedium)
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VistaPreviaPerfil() {
    TemaCookingHookah {
        PantallaPerfil("correo@ejemplo.com", ModoTema.SISTEMA, {}, {}, {})
    }
}

@Preview(
    showBackground = true,
    widthDp = 800,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun VistaPreviaPerfilOscuro() {
    TemaCookingHookah(temaOscuro = true) {
        PantallaPerfil("correo@ejemplo.com", ModoTema.OSCURO, {}, {}, {})
    }
}
