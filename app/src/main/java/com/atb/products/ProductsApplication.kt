package com.atb.products

import android.app.Application
import android.util.Log.e
import com.atb.products.domain.repository.ProductRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltAndroidApp
class ProductsApplication : Application() {

    @Inject
    lateinit var productRepository: ProductRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch {
            try {
                productRepository.syncProducts()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                e(
                    ProductsApplication::class.simpleName,
                    t.message ?: getString(R.string.error_unknown)
                )
            }
        }
    }
}
