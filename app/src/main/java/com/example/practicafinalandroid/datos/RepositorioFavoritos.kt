package com.example.practicafinalandroid.datos

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class RepositorioFavoritos(contexto: Context) {
    private val preferencias = contexto.applicationContext.getSharedPreferences(
        "favoritos",
        Context.MODE_PRIVATE
    )

    fun esFavorita(idUsuario: String, idMezcla: String): Boolean =
        preferencias.getBoolean(claveFavorito(idUsuario, idMezcla), false)

    fun observarFavoritas(idUsuario: String): Flow<Set<String>> {
        val prefijo = prefijoUsuario(idUsuario)
        return callbackFlow<Unit> {
            val observador = SharedPreferences.OnSharedPreferenceChangeListener { _, clave ->
                if (clave == null || clave.startsWith(prefijo)) {
                    trySend(Unit)
                }
            }
            preferencias.registerOnSharedPreferenceChangeListener(observador)
            trySend(Unit)
            awaitClose { preferencias.unregisterOnSharedPreferenceChangeListener(observador) }
        }.conflate().map {
            preferencias.all.entries
                .filter { (clave, valor) -> clave.startsWith(prefijo) && valor == true }
                .map { it.key.removePrefix(prefijo) }
                .toSet()
        }.distinctUntilChanged()
    }

    fun guardar(idUsuario: String, idMezcla: String, esFavorita: Boolean) {
        preferencias.edit()
            .putBoolean(claveFavorito(idUsuario, idMezcla), esFavorita)
            .apply()
    }

    private fun prefijoUsuario(idUsuario: String): String = "${idUsuario.length}:$idUsuario:"

    private fun claveFavorito(idUsuario: String, idMezcla: String): String =
        prefijoUsuario(idUsuario) + idMezcla
}
