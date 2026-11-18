package com.example.practicafinalandroid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val ColoresOscuros = darkColorScheme(
    primary = MentaClara,
    onPrimary = FondoOscuro,
    primaryContainer = MentaClara.copy(alpha = 0.14f),
    onPrimaryContainer = MentaClara,
    secondary = MentaClara,
    tertiary = NaranjaClaro,
    background = FondoOscuro,
    onBackground = TextoClaro,
    surface = SuperficieOscura,
    onSurface = TextoClaro,
    surfaceVariant = SuperficieOscura,
    onSurfaceVariant = TextoClaro.copy(alpha = 0.75f),
    outline = TextoClaro.copy(alpha = 0.45f)
)

private val ColoresClaros = lightColorScheme(
    primary = MentaOscura,
    onPrimary = FondoClaro,
    primaryContainer = MentaClara.copy(alpha = 0.35f),
    onPrimaryContainer = MentaOscura,
    secondary = MentaOscura,
    tertiary = NaranjaOscuro,
    background = FondoClaro,
    onBackground = TextoOscuro,
    surface = SuperficieClara,
    onSurface = TextoOscuro,
    surfaceVariant = SuperficieClara,
    onSurfaceVariant = TextoOscuro.copy(alpha = 0.75f),
    outline = TextoOscuro.copy(alpha = 0.45f)
)

@Composable
fun TemaCookingHookah(
    temaOscuro: Boolean = isSystemInDarkTheme(),
    coloresDinamicos: Boolean = false,
    contenido: @Composable () -> Unit
) {
    val esquemaColores = when {
        coloresDinamicos && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val contexto = LocalContext.current
            if (temaOscuro) dynamicDarkColorScheme(contexto) else dynamicLightColorScheme(contexto)
        }

        temaOscuro -> ColoresOscuros
        else -> ColoresClaros
    }

    MaterialTheme(
        colorScheme = esquemaColores,
        typography = Tipografia,
        content = contenido
    )
}
