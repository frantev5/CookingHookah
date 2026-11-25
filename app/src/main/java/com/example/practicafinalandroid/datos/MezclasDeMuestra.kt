package com.example.practicafinalandroid.datos

import androidx.annotation.StringRes
import com.example.practicafinalandroid.R

enum class PerfilMezcla(@StringRes val nombre: Int, @StringRes val filtro: Int) {
    FRUTAL(R.string.perfil_frutal, R.string.filtro_frutales),
    FRESCA(R.string.perfil_fresca, R.string.filtro_frescas),
    DULCE(R.string.perfil_dulce, R.string.filtro_dulces),
    CITRICA(R.string.perfil_citrica, R.string.filtro_citricas)
}

data class ProductoShisha(val marca: String, val nombre: String, val enlaceEnvase: String)

data class SaborMezcla(val producto: ProductoShisha, val porcentaje: Int)

data class MezclaComunidad(
    @StringRes val nombre: Int,
    val perfiles: List<PerfilMezcla>,
    val sabores: List<SaborMezcla>
)

private val love66 = ProductoShisha(
    "Adalya",
    "Love 66",
    "https://www.adalyatobacco.com/tr/product-detail/love66_53"
)

val mezclasComunidad = listOf(
    MezclaComunidad(
        nombre = R.string.mezcla_love_lady,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(love66, 50),
            SaborMezcla(
                ProductoShisha("Adalya", "Lady Killer", "https://www.adalyatobacco.com/tr/product-detail/lady-killer_4950"),
                50
            )
        )
    ),
    MezclaComunidad(
        nombre = R.string.mezcla_naranja_limon_menta,
        perfiles = listOf(PerfilMezcla.CITRICA, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha(
                    "Al Fakher",
                    "Orange",
                    "https://images.squarespace-cdn.com/content/v1/66b4885f1e86da03215efed0/47a0e892-b3ca-4b42-9a40-74bae8623808/ORANGE.png"
                ),
                40
            ),
            SaborMezcla(
                ProductoShisha(
                    "Al Fakher",
                    "Lemon",
                    "https://images.squarespace-cdn.com/content/v1/66b4885f1e86da03215efed0/e5f886cd-dad8-4215-bb1c-62070e8c4238/LEMON.png"
                ),
                40
            ),
            SaborMezcla(
                ProductoShisha(
                    "Al Fakher",
                    "Mint",
                    "https://images.squarespace-cdn.com/content/v1/66b4885f1e86da03215efed0/8e9fc407-3308-4b3f-80b7-8e31d1392beb/MINT.png"
                ),
                20
            )
        )
    ),
    MezclaComunidad(
        nombre = R.string.mezcla_love_lucid,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(love66, 80),
            SaborMezcla(
                ProductoShisha(
                    "Al Fakher",
                    "Lucid Dream",
                    "https://images.squarespace-cdn.com/content/v1/66b4885f1e86da03215efed0/c174207a-4601-4797-85e2-32ba16c01514/LUCID_DREAM_2.png"
                ),
                20
            )
        )
    ),
    MezclaComunidad(
        nombre = R.string.mezcla_kiwi_lima,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.CITRICA),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Kiwi Smoothie",
                    "https://musthave.ru/tabak-dlya-kalyana-musthave-kiwi-smoothie/"
                ),
                50
            ),
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Lemon-Lime",
                    "https://musthave.ru/tabak-dlya-kalyana-musthave-lemon-lime/"
                ),
                50
            )
        )
    ),
    MezclaComunidad(
        nombre = R.string.mezcla_arroz_bergamota,
        perfiles = listOf(PerfilMezcla.DULCE, PerfilMezcla.CITRICA),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha("MustHave", "Milky Rice", "https://musthave.ru/tabak-dlya-kalyana-musthave-milky-rice/"),
                60
            ),
            SaborMezcla(
                ProductoShisha("Darkside", "Bergamonstr", "https://darkside-world.com/products/catalog/bergamonstr"),
                40
            )
        )
    ),
    MezclaComunidad(
        nombre = R.string.mezcla_angel_pina,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.DULCE),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha(
                    "Adalya",
                    "Angel Lips",
                    "https://www.adalyatobacco.com/tr/product-detail/angel-lips_495452"
                ),
                60
            ),
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Pineapple Rings",
                    "https://musthave.ru/tabak-dlya-kalyana-musthave-pineapple-rings/"
                ),
                40
            )
        )
    )
)
