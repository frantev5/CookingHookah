package com.example.practicafinalandroid.datos

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositorioRecetasPropiasTest {
    @Test
    fun separaCuentasYConservaIngredientesAlReabrir() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val grupo = UUID.randomUUID().toString()
        val archivo = "prueba-recetario-$grupo.db"
        val cuentaA = "$grupo-A"
        val cuentaB = "$grupo-B"
        val fotos = FotosLaboratorio(contexto)
        fun abrirBase() = Room.databaseBuilder(contexto, BaseDatosRecetas::class.java, archivo).build()
        var base = abrirBase()

        try {
            var repositorio = RepositorioRecetasPropias(base, fotos)
            val primero = SaborMezcla(productosCatalogo[0], 40)
            val segundo = SaborMezcla(productosCatalogo[1], 60)
            val original = RecetaPropia("mismo-id", "Receta A", listOf(PerfilMezcla.FRESCA), listOf(primero, segundo))
            val otraCuenta = original.copy(nombre = "Receta B")
            repositorio.guardar(cuentaA, original)
            repositorio.guardar(cuentaB, otraCuenta)

            val editada = original.copy(
                nombre = "Receta editada",
                perfiles = listOf(PerfilMezcla.DULCE),
                sabores = listOf(segundo.copy(porcentaje = 70), primero.copy(porcentaje = 30))
            )
            repositorio.guardar(cuentaA, editada)
            val repetidos = listOf(primero.copy(porcentaje = 50), primero.copy(porcentaje = 50))
            val error = runCatching { repositorio.guardar(cuentaA, editada.copy(sabores = repetidos)) }
            assertTrue(error.exceptionOrNull() is IllegalArgumentException)

            base.close()
            base = abrirBase()
            repositorio = RepositorioRecetasPropias(base, fotos)
            assertEquals(listOf(editada), repositorio.observarRecetas(cuentaA).first())
            assertEquals(listOf(otraCuenta), repositorio.observarRecetas(cuentaB).first())

            val pendiente = fotos.prepararCaptura(cuentaA, true, original.id)
            repositorio.eliminar(cuentaA, original.id)
            assertTrue(runCatching { fotos.uriCaptura(cuentaA, true, original.id, pendiente) }.isFailure)
            assertTrue(repositorio.observarRecetas(cuentaA).first().isEmpty())
            assertEquals(listOf(otraCuenta), repositorio.observarRecetas(cuentaB).first())
            base.openHelper.readableDatabase.query(
                "SELECT COUNT(*) FROM ingredientes WHERE idUsuario = ?", arrayOf(cuentaA)
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
        } finally {
            fotos.eliminarFotos(cuentaA, true, "mismo-id")
            base.close()
            contexto.deleteDatabase(archivo)
        }
    }
}
