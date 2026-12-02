package com.example.practicafinalandroid.ui.laboratorio

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.FotosLaboratorio

@Composable
internal fun FotoLaboratorio(idUsuario: String, esPropia: Boolean, idMezcla: String) {
    val contexto = LocalContext.current.applicationContext
    val fabrica = remember(contexto, idUsuario, esPropia, idMezcla) {
        viewModelFactory {
            initializer {
                FotoLaboratorioViewModel(
                    FotosLaboratorio(contexto), idUsuario, esPropia, idMezcla, createSavedStateHandle()
                )
            }
        }
    }
    val modelo: FotoLaboratorioViewModel = viewModel(factory = fabrica)
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { aceptada ->
        modelo.recibirResultado(aceptada)
    }
    val uri = estado.uriParaAbrir
    LaunchedEffect(uri) {
        if (uri != null) {
            modelo.camaraLanzada()
            try {
                camara.launch(uri)
            } catch (_: ActivityNotFoundException) {
                modelo.recibirResultado(false, R.string.foto_sin_camara)
            } catch (_: SecurityException) {
                modelo.recibirResultado(false, R.string.foto_camara_bloqueada)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.foto_titulo),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        estado.archivo?.let { archivo ->
            key(archivo, estado.revision) {
                val peticion = remember(archivo) {
                    ImageRequest.Builder(contexto).data(archivo)
                        .memoryCachePolicy(CachePolicy.DISABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .build()
                }
                AsyncImage(
                    model = peticion,
                    contentDescription = stringResource(R.string.foto_guardada),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(12.dp))
                )
            }
        }
        OutlinedButton(onClick = modelo::hacerFoto, enabled = !estado.ocupada) {
            Text(stringResource(if (estado.archivo == null) R.string.foto_hacer else R.string.foto_cambiar))
        }
        estado.aviso?.let { aviso ->
            Text(
                text = stringResource(aviso),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}
