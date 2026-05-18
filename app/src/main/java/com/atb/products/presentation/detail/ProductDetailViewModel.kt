package com.atb.products.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.atb.products.domain.model.Product
import com.atb.products.domain.repository.ProductRepository
import com.atb.products.navigation.ProductDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
) : ViewModel() {

    private val productId = savedStateHandle.toRoute<ProductDetailRoute>().productId

    private val _product = MutableStateFlow<Product?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<Throwable?>(null)

    val product: StateFlow<Product?> = _product.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val error: StateFlow<Throwable?> = _error.asStateFlow()

    init {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _product.value = repository.getProductById(productId)
            } catch (e: Exception) {
                _product.value = null
                _error.value = e
            } finally {
                _isLoading.value = false
            }
        }
    }
}
