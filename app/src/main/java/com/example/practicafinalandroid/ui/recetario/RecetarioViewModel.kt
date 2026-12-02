package com.example.practicafinalandroid.ui.recetario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicafinalandroid.datos.RecetaPropia
import com.example.practicafinalandroid.datos.RepositorioRecetasPropias
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class Guardado { LISTO, EN_CURSO, COMPLETADO, ERROR }

internal data class EstadoRecetario(
    val recetas: List<RecetaPropia> = emptyList(),
    val cargando: Boolean = true,
    val errorLectura: Boolean = false,
    val guardado: Guardado = Guardado.LISTO,
    val errorAlEliminar: Boolean = false
)

internal class RecetarioViewModel(
    private val repositorio: RepositorioRecetasPropias,
    private val idUsuario: String
) : ViewModel() {
    private val estadoInterno = MutableStateFlow(EstadoRecetario())
    val estado = estadoInterno.asStateFlow()
    private var lectura: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        lectura?.cancel()
        estadoInterno.update { it.copy(cargando = true, errorLectura = false) }
        lectura = viewModelScope.launch {
            repositorio.observarRecetas(idUsuario)
                .catch { estadoInterno.update { it.copy(cargando = false, errorLectura = true) } }
                .collect { recetas ->
                    estadoInterno.update { it.copy(recetas = recetas, cargando = false) }
                }
        }
    }

    fun prepararEditor() {
        estadoInterno.update { it.copy(guardado = Guardado.LISTO) }
    }

    fun guardar(receta: RecetaPropia) {
        if (estado.value.guardado == Guardado.EN_CURSO) return
        estadoInterno.update { it.copy(guardado = Guardado.EN_CURSO) }
        viewModelScope.launch {
            try {
                repositorio.guardar(idUsuario, receta)
                estadoInterno.update { it.copy(guardado = Guardado.COMPLETADO) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                estadoInterno.update { it.copy(guardado = Guardado.ERROR) }
            }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(idUsuario, id)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                estadoInterno.update { it.copy(errorAlEliminar = true) }
            }
        }
    }

    fun cerrarErrorDeBorrado() {
        estadoInterno.update { it.copy(errorAlEliminar = false) }
    }
}
