package com.example.practicafinalandroid.ui.login

import android.util.Patterns
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

@Composable
fun PantallaAcceso(
    alEnviar: (String, String) -> Unit,
    alCambiarPantalla: () -> Unit,
    estado: EstadoAcceso,
    limpiarError: () -> Unit,
    esRegistro: Boolean = false,
    modifier: Modifier = Modifier
) {
    var correo by rememberSaveable { mutableStateOf("") }
    // La contraseña permanece únicamente en memoria mientras existe esta pantalla.
    var contrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var formularioEnviado by remember { mutableStateOf(false) }

    var repetirContrasena by remember { mutableStateOf("") }

    val gestorFoco = LocalFocusManager.current
    val correoValido = Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
    val errorContrasena = when {
        contrasena.isBlank() -> R.string.acceso_error_contrasena
        esRegistro && contrasena.length < 6 -> R.string.acceso_error_debil
        else -> null
    }
    val contrasenasDistintas = esRegistro && repetirContrasena != contrasena

    fun validarAcceso() {
        if (estado.cargando) return
        formularioEnviado = true
        if (correoValido && errorContrasena == null && !contrasenasDistintas) {
            gestorFoco.clearFocus()
            alEnviar(correo.trim(), contrasena)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { rellenoInterior ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(rellenoInterior)
                .consumeWindowInsets(rellenoInterior)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(
                            modifier = Modifier.size(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.acceso_iniciales),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.acceso_lema),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(36.dp))
                Text(
                    text = stringResource(
                        if (esRegistro) R.string.acceso_crear_cuenta else R.string.acceso_bienvenida
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (esRegistro) R.string.registro_descripcion else R.string.acceso_descripcion
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        limpiarError()
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.acceso_correo)) },
                    placeholder = { Text(stringResource(R.string.acceso_ejemplo_correo)) },
                    singleLine = true,
                    isError = formularioEnviado && !correoValido,
                    supportingText = if (formularioEnviado && !correoValido) {
                        { Text(stringResource(R.string.acceso_error_correo)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { gestorFoco.moveFocus(FocusDirection.Down) }
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = {
                        contrasena = it
                        limpiarError()
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.acceso_contrasena)) },
                    singleLine = true,
                    isError = formularioEnviado && errorContrasena != null,
                    supportingText = if (formularioEnviado && errorContrasena != null) {
                        { Text(stringResource(errorContrasena)) }
                    } else null,
                    visualTransformation = if (contrasenaVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = { contrasenaVisible = !contrasenaVisible },
                            enabled = !estado.cargando
                        ) {
                            Text(
                                stringResource(
                                    if (contrasenaVisible) R.string.acceso_ocultar_contrasena
                                    else R.string.acceso_mostrar_contrasena
                                )
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (esRegistro) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { gestorFoco.moveFocus(FocusDirection.Down) },
                        onDone = { validarAcceso() }
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                if (esRegistro) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = repetirContrasena,
                        onValueChange = {
                            repetirContrasena = it
                            limpiarError()
                        },
                        enabled = !estado.cargando,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.registro_repetir_contrasena)) },
                        singleLine = true,
                        isError = formularioEnviado && contrasenasDistintas,
                        supportingText = if (formularioEnviado && contrasenasDistintas) {
                            { Text(stringResource(R.string.registro_error_confirmacion)) }
                        } else null,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { validarAcceso() }),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                estado.error?.let { mensaje ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(mensaje),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { validarAcceso() },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(
                            when {
                                estado.cargando && esRegistro -> R.string.registro_creando
                                estado.cargando -> R.string.acceso_entrando
                                esRegistro -> R.string.acceso_crear_cuenta
                                else -> R.string.acceso_entrar
                            }
                        ),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                if (estado.cargando) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            if (esRegistro) R.string.registro_con_cuenta else R.string.acceso_sin_cuenta
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    TextButton(
                        onClick = alCambiarPantalla,
                        enabled = !estado.cargando
                    ) {
                        Text(
                            stringResource(
                                if (esRegistro) R.string.registro_volver else R.string.acceso_crear_cuenta
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Login claro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun VistaPreviaAcceso() {
    TemaCookingHookah(temaOscuro = false, coloresDinamicos = false) {
        PantallaAcceso(
            alEnviar = { _, _ -> },
            alCambiarPantalla = {},
            estado = EstadoAcceso(),
            limpiarError = {}
        )
    }
}

@Preview(name = "Login oscuro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun VistaPreviaAccesoOscuro() {
    TemaCookingHookah(temaOscuro = true, coloresDinamicos = false) {
        PantallaAcceso(
            alEnviar = { _, _ -> },
            alCambiarPantalla = {},
            estado = EstadoAcceso(),
            limpiarError = {}
        )
    }
}

@Preview(name = "Login horizontal", showBackground = true, widthDp = 800, heightDp = 360)
@Composable
fun VistaPreviaAccesoHorizontal() {
    TemaCookingHookah(temaOscuro = false, coloresDinamicos = false) {
        PantallaAcceso(
            alEnviar = { _, _ -> },
            alCambiarPantalla = {},
            estado = EstadoAcceso(),
            limpiarError = {}
        )
    }
}

@Preview(name = "Crear cuenta", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun VistaPreviaRegistro() {
    TemaCookingHookah {
        PantallaAcceso(
            alEnviar = { _, _ -> },
            alCambiarPantalla = {},
            estado = EstadoAcceso(),
            limpiarError = {},
            esRegistro = true
        )
    }
}
