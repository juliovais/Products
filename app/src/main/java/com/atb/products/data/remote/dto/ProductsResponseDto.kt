package com.atb.products.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProductsResponseDto(
    val products: List<ProductDto>,
    val total: Int,
)
