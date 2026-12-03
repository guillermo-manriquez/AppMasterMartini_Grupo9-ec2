package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.ProductItem

interface ProductRepository {
    fun getFeaturedProducts(): List<ProductItem>
}
