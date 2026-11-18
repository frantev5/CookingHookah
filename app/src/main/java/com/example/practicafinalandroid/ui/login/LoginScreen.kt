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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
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
import kotlinx.coroutines.launch

@Composable
fun PantallaAcceso(modifier: Modifier = Modifier) {
    var correo by rememberSaveable { mutableStateOf("") }
    // La contraseña permanece únicamente en memoria mientras existe esta pantalla.
    var contrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var formularioEnviado by remember { mutableStateOf(false) }

    val estadoAvisos = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    val gestorFoco = LocalFocusManager.current
    val mensajeProximamente = stringResource(R.string.acceso_aviso_proximamente)
    val correoIncorrecto = formularioEnviado && !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
    val contrasenaVacia = formularioEnviado && contrasena.isBlank()

    fun mostrarAviso() {
        gestorFoco.clearFocus()
        alcance.launch {
            estadoAvisos.currentSnackbarData?.dismiss()
            estadoAvisos.showSnackbar(mensajeProximamente)
        }
    }

    // Esta primera versión valida el formulario; todavía no autentica al usuario.
    fun validarAcceso() {
        correo = correo.trim()
        formularioEnviado = true
        if (Patterns.EMAIL_ADDRESS.matcher(correo).matches() && contrasena.isNotBlank()) {
            mostrarAviso()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(estadoAvisos) }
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
                    text = stringResource(R.string.acceso_bienvenida),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.acceso_descripcion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.acceso_correo)) },
                    placeholder = { Text(stringResource(R.string.acceso_ejemplo_correo)) },
                    singleLine = true,
                    isError = correoIncorrecto,
                    supportingText = if (correoIncorrecto) {
                        { Text(stringResource(R.string.acceso_error_correo)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { gestorFoco.moveFocus(FocusDirection.Next) }
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.acceso_contrasena)) },
                    singleLine = true,
                    isError = contrasenaVacia,
                    supportingText = if (contrasenaVacia) {
                        { Text(stringResource(R.string.acceso_error_contrasena)) }
                    } else null,
                    visualTransformation = if (contrasenaVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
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
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { validarAcceso() }),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { validarAcceso() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.acceso_entrar),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.acceso_sin_cuenta),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = { mostrarAviso() }) {
                        Text(stringResource(R.string.acceso_crear_cuenta))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.acceso_estado),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(name = "Login claro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun VistaPreviaAcceso() {
    TemaCookingHookah(temaOscuro = false, coloresDinamicos = false) {
        PantallaAcceso()
    }
}

@Preview(name = "Login oscuro", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun VistaPreviaAccesoOscuro() {
    TemaCookingHookah(temaOscuro = true, coloresDinamicos = false) {
        PantallaAcceso()
    }
}

@Preview(name = "Login horizontal", showBackground = true, widthDp = 800, heightDp = 360)
@Composable
fun VistaPreviaAccesoHorizontal() {
    TemaCookingHookah(temaOscuro = false, coloresDinamicos = false) {
        PantallaAcceso()
    }
}
