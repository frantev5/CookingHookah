package com.example.practicafinalandroid.ui.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.RepositorioAutenticacion
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EstadoAcceso(
    val correoUsuario: String? = null,
    val cargando: Boolean = false,
    @StringRes val error: Int? = null,
    val idUsuario: String? = null
)

class AccesoViewModel(
    private val repositorio: RepositorioAutenticacion
) : ViewModel() {
    private val _estado = MutableStateFlow(
        repositorio.usuarioActual.let { usuario ->
            EstadoAcceso(
                correoUsuario = usuario?.correo,
                error = if (repositorio.configurado) null else R.string.acceso_error_configuracion,
                idUsuario = usuario?.id
            )
        }
    )
    val estado: StateFlow<EstadoAcceso> = _estado.asStateFlow()

    private var activo = true
    private val dejarDeObservar = repositorio.observarSesion { usuario ->
        if (activo) {
            _estado.update {
                it.copy(correoUsuario = usuario?.correo, idUsuario = usuario?.id)
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        autenticar(correo, contrasena, registrando = false)
    }

    fun crearCuenta(correo: String, contrasena: String) {
        autenticar(correo, contrasena, registrando = true)
    }

    fun cerrarSesion() {
        if (_estado.value.cargando) return
        try {
            repositorio.cerrarSesion()
            _estado.value = EstadoAcceso(
                error = if (repositorio.configurado) null else R.string.acceso_error_configuracion
            )
        } catch (error: Exception) {
            _estado.update { it.copy(error = R.string.acceso_error_general) }
        }
    }

    fun limpiarError() {
        _estado.update { it.copy(error = null) }
    }

    private fun autenticar(correo: String, contrasena: String, registrando: Boolean) {
        if (_estado.value.cargando) return
        if (!repositorio.configurado) {
            _estado.update { it.copy(error = R.string.acceso_error_configuracion) }
            return
        }

        _estado.update { it.copy(cargando = true, error = null) }
        val alTerminar: (Exception?) -> Unit = { error ->
            if (activo) {
                _estado.update {
                    val usuario = repositorio.usuarioActual
                    it.copy(
                        correoUsuario = usuario?.correo,
                        idUsuario = usuario?.id,
                        cargando = false,
                        error = error?.let { causa -> obtenerMensaje(causa, registrando) }
                    )
                }
            }
        }

        // Solo el correo se normaliza; la contraseña se entrega sin modificar.
        if (registrando) {
            repositorio.crearCuenta(correo.trim(), contrasena, alTerminar)
        } else {
            repositorio.iniciarSesion(correo.trim(), contrasena, alTerminar)
        }
    }

    @StringRes
    private fun obtenerMensaje(error: Exception, registrando: Boolean): Int {
        return when (error) {
            is FirebaseNetworkException -> R.string.acceso_error_red
            is FirebaseTooManyRequestsException -> R.string.acceso_error_limite
            is FirebaseAuthException -> when (error.errorCode) {
                "ERROR_WEAK_PASSWORD",
                "ERROR_PASSWORD_DOES_NOT_MEET_REQUIREMENTS" -> R.string.acceso_error_debil

                "ERROR_EMAIL_ALREADY_IN_USE" -> R.string.acceso_error_registro

                "ERROR_INVALID_EMAIL",
                "ERROR_INVALID_CREDENTIAL",
                "ERROR_INVALID_LOGIN_CREDENTIALS",
                "ERROR_WRONG_PASSWORD",
                "ERROR_USER_NOT_FOUND",
                "ERROR_USER_DISABLED" -> if (registrando) {
                    R.string.acceso_error_registro
                } else {
                    R.string.acceso_error_credenciales
                }

                "ERROR_OPERATION_NOT_ALLOWED",
                "ERROR_APP_NOT_AUTHORIZED",
                "ERROR_INVALID_API_KEY",
                "ERROR_API_KEY_NOT_VALID",
                "ERROR_CONFIGURATION_NOT_FOUND" -> R.string.acceso_error_configuracion

                else -> if (registrando) {
                    R.string.acceso_error_registro
                } else {
                    R.string.acceso_error_general
                }
            }

            else -> R.string.acceso_error_general
        }
    }

    override fun onCleared() {
        activo = false
        dejarDeObservar()
        super.onCleared()
    }
}
