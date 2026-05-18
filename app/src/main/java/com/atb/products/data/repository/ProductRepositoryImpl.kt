package com.atb.products.data.repository

import com.atb.products.data.local.dao.ProductDao
import com.atb.products.data.local.entity.toDomain
import com.atb.products.data.remote.ProductsApi
import com.atb.products.data.remote.dto.toEntity
import com.atb.products.domain.model.Product
import com.atb.products.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val dao: ProductDao,
    private val api: ProductsApi,
) : ProductRepository {

    override fun getProducts(): Flow<List<Product>> =
        dao.getAllProducts().map { list -> list.map { it.toDomain() } }

    override suspend fun getProductById(id: Int): Product? =
        dao.getProductById(id)?.toDomain()

    override suspend fun syncProducts() {
        do {
            val count = dao.getProductCount()
            val response = api.getProducts(limit = PAGE_SIZE, skip = count)

            dao.insertAll(response.products.map { it.toEntity() })

        } while (
            response.products.isNotEmpty() &&
            dao.getProductCount() < response.total
        )
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
