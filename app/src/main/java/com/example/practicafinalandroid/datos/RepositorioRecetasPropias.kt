package com.example.practicafinalandroid.datos

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RecetaPropia(
    val id: String,
    val nombre: String,
    val perfiles: List<PerfilMezcla>,
    val sabores: List<SaborMezcla>
)

class RepositorioRecetasPropias internal constructor(
    private val base: BaseDatosRecetas,
    private val fotos: FotosLaboratorio
) {
    constructor(contexto: Context) : this(BaseDatosRecetas.obtener(contexto), FotosLaboratorio(contexto))

    private val dao = base.recetas()

    private val productos = productosCatalogo.associateBy { it.marca to it.nombre }

    fun observarRecetas(idUsuario: String): Flow<List<RecetaPropia>> =
        dao.observar(idUsuario).map { filas ->
            filas.groupBy { it.id }.values.map { ingredientes ->
                val ficha = ingredientes.first()
                RecetaPropia(
                    id = ficha.id,
                    nombre = ficha.nombre,
                    perfiles = ficha.perfiles.split(",").mapNotNull { nombre ->
                        PerfilMezcla.entries.find { it.name == nombre }
                    },
                    sabores = ingredientes.map { ingrediente ->
                        val producto = productos[ingrediente.marca to ingrediente.sabor]
                            ?: ProductoShisha(ingrediente.marca, ingrediente.sabor, ingrediente.urlImagen)
                        SaborMezcla(producto, ingrediente.porcentaje)
                    }
                )
            }
        }

    suspend fun guardar(idUsuario: String, receta: RecetaPropia) {
        require(idUsuario.isNotBlank() && receta.id.isNotBlank() && receta.nombre.isNotBlank())
        require(receta.perfiles.isNotEmpty())
        val sabores = receta.sabores
        require(sabores.size in 2..4 && sabores.all { it.porcentaje in 1..100 })
        require(sabores.sumOf { it.porcentaje } == 100)
        val claves = sabores.map { it.producto.marca to it.producto.nombre }
        require(claves.distinct().size == sabores.size && claves.all { it in productos })

        val ficha = FichaReceta(
            idUsuario = idUsuario,
            id = receta.id,
            nombre = receta.nombre.trim(),
            perfiles = receta.perfiles.distinct().joinToString(",") { it.name }
        )
        val ingredientes = sabores.mapIndexed { posicion, sabor ->
            val producto = productos.getValue(claves[posicion])
            IngredienteReceta(
                idUsuario = idUsuario,
                idReceta = receta.id,
                posicion = posicion,
                marca = producto.marca,
                sabor = producto.nombre,
                urlImagen = producto.urlImagen,
                porcentaje = sabor.porcentaje
            )
        }
        dao.guardar(ficha, ingredientes)
    }

    suspend fun eliminar(idUsuario: String, id: String) {
        require(idUsuario.isNotBlank() && id.isNotBlank())
        base.withTransaction {
            dao.eliminar(idUsuario, id)
            fotos.eliminarFotos(idUsuario, esPropia = true, idMezcla = id)
        }
    }
}
