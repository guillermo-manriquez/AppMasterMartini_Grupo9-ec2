package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.ProductItem

/**
 * Contrato del catálogo de productos Master Martini.
 * Implementación en la app: [ProductRepositoryLocal] (datos en memoria).
 */
interface ProductRepository {
    fun getFeaturedProducts(): List<ProductItem>
}
