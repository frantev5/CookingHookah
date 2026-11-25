package com.example.practicafinalandroid.datos

import android.content.Context
import com.example.practicafinalandroid.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth

fun crearAutenticacion(contexto: Context): FirebaseAuth? {
    if (!BuildConfig.DEBUG || !BuildConfig.ACCESO_LOCAL) {
        return FirebaseApp.initializeApp(contexto)?.let { FirebaseAuth.getInstance(it) }
    }

    val nombre = "acceso-local"
    val existente = FirebaseApp.getApps(contexto).firstOrNull { it.name == nombre }
    if (existente != null) return FirebaseAuth.getInstance(existente)

    val opciones = FirebaseOptions.Builder()
        .setProjectId("demo-cookinghookah")
        .setApplicationId("1:1234567890:android:0000000000000000")
        .setApiKey("demo-key")
        .build()
    val appLocal = FirebaseApp.initializeApp(contexto, opciones, nombre)
    return FirebaseAuth.getInstance(appLocal).apply {
        useEmulator("10.0.2.2", 9099)
    }
}
