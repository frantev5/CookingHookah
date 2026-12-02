package com.example.practicafinalandroid.datos

import androidx.annotation.StringRes
import com.example.practicafinalandroid.R

enum class PerfilMezcla(@StringRes val nombre: Int, @StringRes val filtro: Int) {
    FRUTAL(R.string.perfil_frutal, R.string.filtro_frutales),
    FRESCA(R.string.perfil_fresca, R.string.filtro_frescas),
    DULCE(R.string.perfil_dulce, R.string.filtro_dulces),
    CITRICA(R.string.perfil_citrica, R.string.filtro_citricas)
}

data class ProductoShisha(val marca: String, val nombre: String, val urlImagen: String)

data class SaborMezcla(val producto: ProductoShisha, val porcentaje: Int)

data class MezclaComunidad(
    val id: String,
    @StringRes val nombre: Int,
    val perfiles: List<PerfilMezcla>,
    val sabores: List<SaborMezcla>
)

private val love66 = ProductoShisha(
    "Adalya",
    "Love 66",
    "https://iconhookah.com/cdn/shop/products/AdalyaLove66250ghookahshishatobacco_800x.jpg?v=1680582383"
)

val mezclasComunidad = listOf(
    MezclaComunidad(
        id = "love-66-lady-killer",
        nombre = R.string.mezcla_love_lady,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.FRESCA),
        sabores = listOf(
            SaborMezcla(love66, 50),
            SaborMezcla(
                ProductoShisha("Adalya", "Lady Killer", "https://cdn.shopify.com/s/files/1/0082/3502/4466/products/AdalyaLadyKiller250ghookahshishatobacco.jpg?v=1676397735&width=540"),
                50
            )
        )
    ),
    MezclaComunidad(
        id = "naranja-limon-menta",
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
        id = "love-66-lucid-dream",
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
        id = "kiwi-lima-limon",
        nombre = R.string.mezcla_kiwi_lima,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.CITRICA),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Kiwi Smoothie",
                    "https://musthave.ru/wa-data/public/shop/products/36/00/36/images/802/802.500x0.png"
                ),
                50
            ),
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Lemon-Lime",
                    "https://musthave.ru/wa-data/public/shop/products/32/00/32/images/821/821.500x0.png"
                ),
                50
            )
        )
    ),
    MezclaComunidad(
        id = "arroz-bergamota",
        nombre = R.string.mezcla_arroz_bergamota,
        perfiles = listOf(PerfilMezcla.DULCE, PerfilMezcla.CITRICA),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha("MustHave", "Milky Rice", "https://musthave.ru/wa-data/public/shop/products/54/00/54/images/854/854.500x0.png"),
                60
            ),
            SaborMezcla(
                ProductoShisha("Darkside", "Bergamonstr", "https://www.shanti.eu/Shanti/media/static-media/da1dd707-6eb9-401d-b276-acc002d36817%40w800.jpg"),
                40
            )
        )
    ),
    MezclaComunidad(
        id = "angel-lips-pina",
        nombre = R.string.mezcla_angel_pina,
        perfiles = listOf(PerfilMezcla.FRUTAL, PerfilMezcla.DULCE),
        sabores = listOf(
            SaborMezcla(
                ProductoShisha(
                    "Adalya",
                    "Angel Lips",
                    "https://iconhookah.com/cdn/shop/products/AdalyahookahshishatobaccoANGELLIPS_41cb65cb-a1e9-4976-8854-af731171c2cb.jpg?v=1676395154&width=540"
                ),
                60
            ),
            SaborMezcla(
                ProductoShisha(
                    "MustHave",
                    "Pineapple Rings",
                    "https://musthave.ru/wa-data/public/shop/products/11/00/11/images/848/848.500x0.png"
                ),
                40
            )
        )
    )
)

private val productosDeRecetas = mezclasComunidad
    .flatMap { mezcla -> mezcla.sabores.map { it.producto } }
    .distinctBy { it.marca to it.nombre }
    .sortedWith(compareBy({ it.marca }, { it.nombre }))

// Los borradores del editor conservan el índice de los productos ya existentes.
val productosCatalogo: List<ProductoShisha> = productosDeRecetas + listOf(
    ProductoShisha("Forever Gold", "Wake Up", "https://forevergold.es/wp-content/uploads/2022/05/WAKE-UP.jpg"),
    ProductoShisha("Dozaj", "R.I.P. Nairobi", "https://ashishe.com/images/xpefvcyvv491vfk6h9cd.jpg")
)
