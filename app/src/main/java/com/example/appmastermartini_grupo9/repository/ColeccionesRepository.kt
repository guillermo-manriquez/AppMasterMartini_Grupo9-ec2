package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.CarpetaRecetas

interface ColeccionesRepository {
    fun obtenerGuardadasIniciales(): Set<Int>

    fun obtenerCarpetasIniciales(): List<CarpetaRecetas>
}
