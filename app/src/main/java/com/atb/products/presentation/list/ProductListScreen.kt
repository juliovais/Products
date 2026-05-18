package com.atb.products.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SentimentNeutral
import androidx.compose.material.icons.outlined.SentimentVeryDissatisfied
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atb.products.R
import com.atb.products.domain.model.Product
import com.atb.products.ui.theme.ProductsTheme

@Composable
fun ProductListScreen(
    windowWidthSizeClass: WindowWidthSizeClass,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessageResource by viewModel.errorMessageResource.collectAsStateWithLifecycle()

    ProductListScreenContent(
        products = products,
        query = query,
        isLoading = isLoading,
        errorMessageResource = errorMessageResource,
        windowWidthSizeClass = windowWidthSizeClass,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onProductClick = onProductClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreenContent(
    products: List<Product>,
    query: String,
    isLoading: Boolean,
    errorMessageResource: Int?,
    windowWidthSizeClass: WindowWidthSizeClass,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onClearQuery = onClearQuery,
                modifier = Modifier
                    .widthIn(
                        max = if (windowWidthSizeClass == WindowWidthSizeClass.Compact) {
                            600.dp
                        } else {
                            720.dp
                        },
                    )
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )

                    errorMessageResource != null -> Text(
                        text = stringResource(errorMessageResource),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    products.isEmpty() && query.isNotBlank() -> Text(
                        text = stringResource(R.string.no_products_match, query),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    windowWidthSizeClass == WindowWidthSizeClass.Compact -> ProductList(
                        products = products,
                        onProductClick = onProductClick,
                    )

                    else -> ProductGrid(
                        products = products,
                        windowWidthSizeClass = windowWidthSizeClass,
                        onProductClick = onProductClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductList(
    products: List<Product>,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier) {
        items(products, key = { it.id }) { product ->
            ProductListItem(
                product = product,
                onClick = { onProductClick(product.id) },
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    windowWidthSizeClass: WindowWidthSizeClass,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minCellSize = if (windowWidthSizeClass == WindowWidthSizeClass.Expanded) {
        280.dp
    } else {
        220.dp
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = minCellSize),
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductGridItem(
                product = product,
                onClick = { onProductClick(product.id) },
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_products)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearQuery) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

@Composable
private fun ProductListItem(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = { Text(product.title) },
        supportingContent = { Text(stringResource(R.string.rating_value, product.rating)) },
        leadingContent = {
            Icon(
                imageVector = ratingIcon(product.rating),
                contentDescription = null,
                tint = ratingColor(product.rating),
            )
        },
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun ProductGridItem(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        ListItem(
            headlineContent = { Text(product.title) },
            supportingContent = {
                Text(
                    text = stringResource(
                        R.string.product_grid_supporting_text,
                        product.price,
                        product.rating,
                    ),
                )
            },
            leadingContent = {
                Icon(
                    imageVector = ratingIcon(product.rating),
                    contentDescription = null,
                    tint = ratingColor(product.rating),
                )
            },
        )
    }
}

@Composable
private fun ratingColor(rating: Double) = when {
    rating < 3.0 -> MaterialTheme.colorScheme.error
    rating < 4.0 -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.primary
}

private fun ratingIcon(rating: Double): ImageVector = when {
    rating < 3.0 -> Icons.Outlined.SentimentVeryDissatisfied
    rating < 4.0 -> Icons.Outlined.SentimentNeutral
    else -> Icons.Outlined.SentimentVerySatisfied
}

@Preview(showBackground = true)
@Composable
private fun ProductListScreenPreview() {
    ProductsTheme {
        ProductListScreenContent(
            products = listOf(
                Product(
                    id = 1,
                    title = "product title 1",
                    description = "product description 1",
                    price = 100.0,
                    discountPercentage = 10.0,
                    rating = 1.0,
                    stock = 10,
                    thumbnail = "",
                ),
                Product(
                    id = 2,
                    title = "product title 2",
                    description = "product description 2",
                    price = 200.0,
                    discountPercentage = 20.0,
                    rating = 2.0,
                    stock = 20,
                    thumbnail = "",
                ),
                Product(
                    id = 3,
                    title = "product title 3",
                    description = "product description 3",
                    price = 300.0,
                    discountPercentage = 30.0,
                    rating = 3.0,
                    stock = 30,
                    thumbnail = "",
                )
            ),
            query = "",
            isLoading = false,
            errorMessageResource = null,
            windowWidthSizeClass = WindowWidthSizeClass.Compact,
            onQueryChange = {},
            onClearQuery = {},
            onProductClick = {},
        )
    }
}
