package com.atb.products.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.atb.products.presentation.detail.ProductDetailScreen
import com.atb.products.presentation.list.ProductListScreen

@Composable
fun AppNavigation(
    windowWidthSizeClass: WindowWidthSizeClass,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = ProductListRoute,
        modifier = modifier,
    ) {
        composable<ProductListRoute> {
            ProductListScreen(
                windowWidthSizeClass = windowWidthSizeClass,
                onProductClick = { productId ->
                    navController.navigate(ProductDetailRoute(productId))
                },
            )
        }
        composable<ProductDetailRoute> {
            ProductDetailScreen(
                windowWidthSizeClass = windowWidthSizeClass,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
