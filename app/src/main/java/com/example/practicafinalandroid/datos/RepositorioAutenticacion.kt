package com.example.practicafinalandroid.datos

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

data class UsuarioSesion(val id: String, val correo: String)

class RepositorioAutenticacion(private val autenticacion: FirebaseAuth?) {
    val configurado: Boolean
        get() = autenticacion != null

    val usuarioActual: UsuarioSesion?
        get() {
            val usuario = autenticacion?.currentUser ?: return null
            val correo = usuario.email ?: return null
            return UsuarioSesion(usuario.uid, correo)
        }

    fun observarSesion(alCambiar: (UsuarioSesion?) -> Unit): () -> Unit {
        val servicio = autenticacion ?: run {
            alCambiar(null)
            return {}
        }
        val observador = FirebaseAuth.AuthStateListener {
            alCambiar(usuarioActual)
        }
        servicio.addAuthStateListener(observador)
        return { servicio.removeAuthStateListener(observador) }
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        alTerminar: (Exception?) -> Unit
    ) {
        ejecutarOperacion(alTerminar) { servicio ->
            servicio.signInWithEmailAndPassword(correo, contrasena)
        }
    }

    fun crearCuenta(
        correo: String,
        contrasena: String,
        alTerminar: (Exception?) -> Unit
    ) {
        ejecutarOperacion(alTerminar) { servicio ->
            servicio.createUserWithEmailAndPassword(correo, contrasena)
        }
    }

    fun cerrarSesion() {
        autenticacion?.signOut()
    }

    private fun ejecutarOperacion(
        alTerminar: (Exception?) -> Unit,
        operacion: (FirebaseAuth) -> Task<AuthResult>
    ) {
        val servicio = autenticacion ?: run {
            alTerminar(IllegalStateException("Firebase no está configurado."))
            return
        }
        try {
            operacion(servicio).addOnCompleteListener { tarea ->
                val error = if (tarea.isSuccessful) {
                    null
                } else {
                    tarea.exception ?: IllegalStateException("La operación no se completó.")
                }
                alTerminar(error)
            }
        } catch (error: Exception) {
            alTerminar(error)
        }
    }
}
