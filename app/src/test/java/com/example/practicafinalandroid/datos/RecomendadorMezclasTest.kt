package com.example.practicafinalandroid.datos

import com.example.practicafinalandroid.datos.PerfilMezcla.CITRICA
import com.example.practicafinalandroid.datos.PerfilMezcla.DULCE
import com.example.practicafinalandroid.datos.PerfilMezcla.FRESCA
import com.example.practicafinalandroid.datos.PerfilMezcla.FRUTAL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecomendadorMezclasTest {

    @Test
    fun sinPerfilesNoProponeMezclas() {
        assertTrue(recomendarMezclas(mezclasComunidad, emptySet()).isEmpty())
    }

    @Test
    fun exigeTodosLosPerfilesElegidos() {
        val recomendaciones = recomendarMezclas(mezclasComunidad, setOf(FRUTAL, FRESCA))

        assertEquals(
            listOf("love-66-lady-killer", "love-66-lucid-dream"),
            recomendaciones.map { it.id }
        )
        assertTrue(recomendarMezclas(mezclasComunidad, setOf(FRUTAL, FRESCA, DULCE)).isEmpty())
    }

    @Test
    fun devuelveTresEnOrdenDeAfinidadYDesempataPorOrdenDelCatalogo() {
        val base = mezclasComunidad.first()
        val amplia = base.copy(id = "amplia", perfiles = listOf(FRUTAL, FRESCA, DULCE))
        val exacta = base.copy(id = "exacta", perfiles = listOf(FRUTAL))
        val fresca = base.copy(id = "fresca", perfiles = listOf(FRUTAL, FRESCA))
        val citrica = base.copy(id = "citrica", perfiles = listOf(FRUTAL, CITRICA))

        val propuestas = recomendarMezclas(listOf(amplia, fresca, exacta, citrica), setOf(FRUTAL))

        assertEquals(listOf(exacta, fresca, citrica), propuestas)
    }
}
