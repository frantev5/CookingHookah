package com.example.practicafinalandroid.datos

import android.content.Context

class RepositorioFavoritos(contexto: Context) {
    private val preferencias = contexto.applicationContext.getSharedPreferences(
        "favoritos",
        Context.MODE_PRIVATE
    )

    fun esFavorita(idUsuario: String, idMezcla: String): Boolean =
        preferencias.getBoolean(claveFavorito(idUsuario, idMezcla), false)

    fun guardar(idUsuario: String, idMezcla: String, esFavorita: Boolean) {
        preferencias.edit()
            .putBoolean(claveFavorito(idUsuario, idMezcla), esFavorita)
            .apply()
    }

    private fun claveFavorito(idUsuario: String, idMezcla: String): String =
        "${idUsuario.length}:$idUsuario:$idMezcla"
}
