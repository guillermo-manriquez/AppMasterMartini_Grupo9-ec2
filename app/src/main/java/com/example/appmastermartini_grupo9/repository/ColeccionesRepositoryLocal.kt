package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.CarpetaRecetas

/**
 * Colecciones iniciales del usuario, en memoria.
 * Implementación local de [ColeccionesRepository] (antes en MainViewModel.crearCarpetasIniciales).
 */
class ColeccionesRepositoryLocal : ColeccionesRepository {

    override fun obtenerGuardadasIniciales(): Set<Int> = setOf(100, 1, 2, 4, 7)

    override fun obtenerCarpetasIniciales(): List<CarpetaRecetas> {
        return listOf(
            CarpetaRecetas(
                id = 1,
                nombre = "Vitrina Pastelería",
                recetasOficialesIds = listOf(100, 1, 5),
                esPrivada = false,
                esGrupo = false,
                actualizadoHace = "2d."
            ),
            CarpetaRecetas(
                id = 2,
                nombre = "Ideas con Ariba",
                recetasOficialesIds = listOf(2, 100, 6),
                esPrivada = false,
                esGrupo = true,
                actualizadoHace = "4d."
            ),
            CarpetaRecetas(
                id = 3,
                nombre = "Bollería & Masas",
                recetasOficialesIds = listOf(3, 7, 5),
                esPrivada = true,
                esGrupo = false,
                actualizadoHace = "1sem."
            ),
            CarpetaRecetas(
                id = 4,
                nombre = "Heladería & Café",
                recetasOficialesIds = listOf(4, 1, 100),
                esPrivada = false,
                esGrupo = false,
                actualizadoHace = "2sem."
            )
        )
    }
}
