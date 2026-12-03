package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.RecetaOficial

interface RecetasDescubreRepository {
    fun obtenerRecetasIniciales(): List<RecetaOficial>
}
