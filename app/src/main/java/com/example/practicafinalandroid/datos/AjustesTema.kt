package com.example.practicafinalandroid.datos

import android.content.Context

enum class ModoTema { SISTEMA, CLARO, OSCURO }

class AjustesTema(contexto: Context) {
    private val preferencias = contexto.applicationContext.getSharedPreferences(
        "ajustes",
        Context.MODE_PRIVATE
    )

    fun obtenerModoTema(): ModoTema {
        val nombre = preferencias.getString("modo_tema", ModoTema.SISTEMA.name)
        return ModoTema.entries.firstOrNull { it.name == nombre } ?: ModoTema.SISTEMA
    }

    fun guardarModoTema(modoTema: ModoTema) {
        preferencias.edit().putString("modo_tema", modoTema.name).apply()
    }
}
