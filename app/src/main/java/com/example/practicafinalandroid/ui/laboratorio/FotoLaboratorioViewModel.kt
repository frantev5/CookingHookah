package com.example.practicafinalandroid.ui.laboratorio

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.FotosLaboratorio
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class EstadoFoto(
    val archivo: File? = null,
    val ocupada: Boolean = true,
    val uriParaAbrir: Uri? = null,
    val revision: Int = 0,
    @StringRes val aviso: Int? = null
)

internal class FotoLaboratorioViewModel(
    private val fotos: FotosLaboratorio,
    private val idUsuario: String,
    private val esPropia: Boolean,
    private val idMezcla: String,
    private val guardado: SavedStateHandle
) : ViewModel() {
    private val estadoInterno = MutableStateFlow(EstadoFoto())
    val estado = estadoInterno.asStateFlow()
    private var tarea: Job? = null

    init {
        val token = guardado.get<String>("captura")
        val resultado = guardado.get<Boolean>("resultado")
        if (token != null && resultado != null) {
            recibirResultado(resultado)
        } else {
            tarea = viewModelScope.launch {
                try {
                    val archivo = withContext(Dispatchers.IO) { fotos.fotoActual(idUsuario, esPropia, idMezcla) }
                    val uri = if (token != null && guardado.get<Boolean>("lanzada") != true) {
                        withContext(Dispatchers.IO) { fotos.uriCaptura(idUsuario, esPropia, idMezcla, token) }
                    } else null
                    estadoInterno.value = EstadoFoto(archivo = archivo, ocupada = token != null, uriParaAbrir = uri)
                } catch (cancelacion: CancellationException) {
                    throw cancelacion
                } catch (_: Exception) {
                    limpiarCaptura()
                    estadoInterno.value = EstadoFoto(ocupada = false, aviso = R.string.foto_error_archivo)
                }
            }
        }
    }

    fun hacerFoto() {
        if (estado.value.ocupada) return
        estadoInterno.update { it.copy(ocupada = true, aviso = null) }
        tarea = viewModelScope.launch {
            try {
                val token = withContext(Dispatchers.IO) { fotos.prepararCaptura(idUsuario, esPropia, idMezcla) }
                guardado["captura"] = token
                val uri = withContext(Dispatchers.IO) { fotos.uriCaptura(idUsuario, esPropia, idMezcla, token) }
                estadoInterno.update { it.copy(uriParaAbrir = uri) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                if (guardado.get<String>("captura") != null) {
                    recibirResultado(false, R.string.foto_error_archivo)
                } else {
                    estadoInterno.update { it.copy(ocupada = false, aviso = R.string.foto_error_archivo) }
                }
            }
        }
    }

    fun camaraLanzada() {
        guardado["lanzada"] = true
        estadoInterno.update { it.copy(uriParaAbrir = null) }
    }

    fun recibirResultado(aceptada: Boolean, @StringRes aviso: Int? = null) {
        val token = guardado.get<String>("captura") ?: return
        guardado["resultado"] = aceptada
        tarea?.cancel()
        tarea = viewModelScope.launch {
            try {
                val archivo = withContext(Dispatchers.IO) {
                    fotos.terminarCaptura(idUsuario, esPropia, idMezcla, token, aceptada)
                }
                estadoInterno.update {
                    it.copy(
                        archivo = archivo, ocupada = false, uriParaAbrir = null,
                        revision = it.revision + 1,
                        aviso = aviso ?: if (aceptada) null else R.string.foto_cancelada
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                val anterior = withContext(Dispatchers.IO) {
                    runCatching { fotos.fotoActual(idUsuario, esPropia, idMezcla) }.getOrNull()
                }
                estadoInterno.update {
                    it.copy(archivo = anterior, ocupada = false, uriParaAbrir = null, aviso = R.string.foto_error_archivo)
                }
            }
            limpiarCaptura()
        }
    }

    private fun limpiarCaptura() {
        guardado.remove<String>("captura")
        guardado.remove<Boolean>("lanzada")
        guardado.remove<Boolean>("resultado")
    }
}
