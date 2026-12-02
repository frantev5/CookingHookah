package com.example.practicafinalandroid.datos

internal fun recomendarMezclas(
    catalogo: List<MezclaComunidad>,
    perfilesElegidos: Set<PerfilMezcla>
): List<MezclaComunidad> {
    if (perfilesElegidos.isEmpty()) return emptyList()

    return catalogo
        .filter { mezcla -> mezcla.perfiles.containsAll(perfilesElegidos) }
        .sortedBy { mezcla -> mezcla.perfiles.size }
        .take(3)
}
