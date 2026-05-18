package com.atb.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atb.products.R
import com.atb.products.domain.model.Product
import com.atb.products.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    repository: ProductRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val allProducts = MutableStateFlow<List<Product>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _errorMessageResource = MutableStateFlow<Int?>(null)

    val searchQuery: StateFlow<String> = query.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val errorMessageResource: StateFlow<Int?> = _errorMessageResource.asStateFlow()

    val products: StateFlow<List<Product>> = combine(
        allProducts,
        query
    ) { products, currentQuery ->
        filter(products, currentQuery)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.getProducts()
                .catch {
                    allProducts.value = emptyList()
                    _errorMessageResource.value = R.string.error_load_products
                    _isLoading.value = false
                }
                .collect { products ->
                    allProducts.value = products
                    _errorMessageResource.value = null
                    _isLoading.value = false
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun clearQuery() {
        query.value = ""
    }

    private fun filter(
        products: List<Product>,
        query: String
    ): List<Product> {

        val terms = normalize(query)
            .split(Regex("\\s+"))
            .filter(String::isNotBlank)

        if (terms.isEmpty()) return products

        return products.filter { product ->

            val text = normalize("${product.title} ${product.description}")

            terms.all(text::contains)
        }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase(Locale.ROOT)
}
