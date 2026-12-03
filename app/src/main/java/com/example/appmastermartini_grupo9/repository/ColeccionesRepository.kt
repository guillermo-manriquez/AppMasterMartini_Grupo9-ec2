package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.CarpetaRecetas

/**
 * Contrato de las colecciones del usuario: recetas guardadas y carpetas.
 * Implementación en la app: [ColeccionesRepositoryLocal] (datos en memoria).
 */
interface ColeccionesRepository {
    /** Ids de las recetas guardadas al abrir la app. */
    fun obtenerGuardadasIniciales(): Set<Int>

    fun obtenerCarpetasIniciales(): List<CarpetaRecetas>
}
