package com.example.practicafinalandroid.datos

import androidx.annotation.StringRes
import com.example.practicafinalandroid.R

enum class PerfilMezcla(@StringRes val nombre: Int, @StringRes val filtro: Int) {
    FRUTAL(R.string.perfil_frutal, R.string.filtro_frutales),
    FRESCA(R.string.perfil_fresca, R.string.filtro_frescas),
    DULCE(R.string.perfil_dulce, R.string.filtro_dulces),
    CITRICA(R.string.perfil_citrica, R.string.filtro_citricas)
}

data class SaborMezcla(@StringRes val nombre: Int, val porcentaje: Int)

data class MezclaDeMuestra(
    @StringRes val nombre: Int,
    val perfiles: List<PerfilMezcla>,
    val sabores: List<SaborMezcla>
)

val mezclasDeMuestra = listOf(
    MezclaDeMuestra(
        nombre = R.string.mezcla_mango_fresco,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(R.string.sabor_mango, 60),
            SaborMezcla(R.string.sabor_menta, 25),
            SaborMezcla(R.string.sabor_lima, 15)
        )
    ),
    MezclaDeMuestra(
        nombre = R.string.mezcla_citrico_suave,
        perfiles = listOf(PerfilMezcla.CITRICA, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(R.string.sabor_limon, 40),
            SaborMezcla(R.string.sabor_naranja, 40),
            SaborMezcla(R.string.sabor_menta, 20)
        )
    ),
    MezclaDeMuestra(
        nombre = R.string.mezcla_frutos_bosque,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.DULCE),
        sabores = listOf(
            SaborMezcla(R.string.sabor_frutos_rojos, 60),
            SaborMezcla(R.string.sabor_uva, 40)
        )
    ),
    MezclaDeMuestra(
        nombre = R.string.mezcla_dulce_tropical,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.DULCE),
        sabores = listOf(
            SaborMezcla(R.string.sabor_pina, 50),
            SaborMezcla(R.string.sabor_coco, 30),
            SaborMezcla(R.string.sabor_vainilla, 20)
        )
    ),
    MezclaDeMuestra(
        nombre = R.string.mezcla_uva_fresca,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(R.string.sabor_uva, 70),
            SaborMezcla(R.string.sabor_menta, 30)
        )
    )
)
