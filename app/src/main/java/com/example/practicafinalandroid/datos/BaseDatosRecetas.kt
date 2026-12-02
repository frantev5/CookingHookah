package com.example.practicafinalandroid.datos

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recetas", primaryKeys = ["idUsuario", "id"])
internal data class FichaReceta(
    val idUsuario: String,
    val id: String,
    val nombre: String,
    val perfiles: String
)

@Entity(
    tableName = "ingredientes",
    primaryKeys = ["idUsuario", "idReceta", "posicion"],
    foreignKeys = [
        ForeignKey(
            entity = FichaReceta::class,
            parentColumns = ["idUsuario", "id"],
            childColumns = ["idUsuario", "idReceta"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
internal data class IngredienteReceta(
    val idUsuario: String,
    val idReceta: String,
    val posicion: Int,
    val marca: String,
    val sabor: String,
    val urlImagen: String,
    val porcentaje: Int
)

internal data class FilaReceta(
    val id: String,
    val nombre: String,
    val perfiles: String,
    val marca: String,
    val sabor: String,
    val urlImagen: String,
    val porcentaje: Int
)

@Dao
internal abstract class RecetasDao {
    @Query(
        """
        SELECT r.id, r.nombre, r.perfiles, i.marca, i.sabor, i.urlImagen, i.porcentaje
        FROM recetas AS r JOIN ingredientes AS i
          ON r.idUsuario = i.idUsuario AND r.id = i.idReceta
        WHERE r.idUsuario = :idUsuario
        ORDER BY r.nombre COLLATE NOCASE, r.id, i.posicion
        """
    )
    abstract fun observar(idUsuario: String): Flow<List<FilaReceta>>

    @Upsert
    protected abstract suspend fun guardarFicha(ficha: FichaReceta)

    @Query("DELETE FROM ingredientes WHERE idUsuario = :idUsuario AND idReceta = :id")
    protected abstract suspend fun quitarIngredientes(idUsuario: String, id: String)

    @Insert
    protected abstract suspend fun insertarIngredientes(ingredientes: List<IngredienteReceta>)

    @Transaction
    open suspend fun guardar(ficha: FichaReceta, ingredientes: List<IngredienteReceta>) {
        guardarFicha(ficha)
        quitarIngredientes(ficha.idUsuario, ficha.id)
        insertarIngredientes(ingredientes)
    }

    @Query("DELETE FROM recetas WHERE idUsuario = :idUsuario AND id = :id")
    abstract suspend fun eliminar(idUsuario: String, id: String)
}

@Database(entities = [FichaReceta::class, IngredienteReceta::class], version = 1, exportSchema = false)
internal abstract class BaseDatosRecetas : RoomDatabase() {
    abstract fun recetas(): RecetasDao

    companion object {
        @Volatile
        private var instancia: BaseDatosRecetas? = null

        fun obtener(contexto: Context): BaseDatosRecetas = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(
                contexto.applicationContext,
                BaseDatosRecetas::class.java,
                "recetario.db"
            ).build().also { instancia = it }
        }
    }
}
