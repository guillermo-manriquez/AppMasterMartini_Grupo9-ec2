package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.RecetaOficial

/**
 * Contrato de las recetas de "Descubre" (oficiales Master Martini + subidas por usuarios).
 * Implementación en la app: [RecetasDescubreRepositoryLocal] (datos en memoria).
 */
interface RecetasDescubreRepository {
    fun obtenerRecetasIniciales(): List<RecetaOficial>
}
