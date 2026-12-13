package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.screens.BagScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.ShopScreen

object StoreRoutes {
    const val SHOP = "shop"
    const val SAVED = "saved"
    const val BAG = "bag"
    const val ORDERS = "orders"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CHECKOUT = "checkout"

    fun productDetail(productId: String) = "product/$productId"
}

private enum class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    SHOP(StoreRoutes.SHOP, R.string.nav_shop, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_tab_shop"),
    SAVED(StoreRoutes.SAVED, R.string.nav_saved, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_tab_saved"),
    BAG(StoreRoutes.BAG, R.string.nav_bag, Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "nav_tab_bag"),
    ORDERS(StoreRoutes.ORDERS, R.string.nav_orders, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_tab_orders"),
}

@Composable
fun AtelierApp(
    viewModel: StoreViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in setOf(
        StoreRoutes.SHOP,
        StoreRoutes.SAVED,
        StoreRoutes.BAG,
        StoreRoutes.ORDERS,
    )

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        val showBagAction = message.startsWith("Added ") && currentRoute != StoreRoutes.BAG
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = if (showBagAction) "View Bag" else null,
            duration = SnackbarDuration.Short,
        )
        viewModel.consumeSnackbar()
        if (result == SnackbarResult.ActionPerformed) {
            navController.navigateToTab(StoreRoutes.BAG)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = if (showTopLevelNav) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val badgeCount = when (tab) {
                                TopLevelTab.BAG -> uiState.totalCartItemCount
                                TopLevelTab.SAVED -> uiState.wishlistIds.size
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateToTab(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        label = stringResource(tab.labelRes),
                                        badgeCount = badgeCount,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopLevelNav && useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val badgeCount = when (tab) {
                                TopLevelTab.BAG -> uiState.totalCartItemCount
                                TopLevelTab.SAVED -> uiState.wishlistIds.size
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navController.navigateToTab(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        icon = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        label = stringResource(tab.labelRes),
                                        badgeCount = badgeCount,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = StoreRoutes.SHOP,
                    ) {
                        composable(StoreRoutes.SHOP) {
                            ShopScreen(
                                uiState = uiState,
                                onCategorySelected = viewModel::selectCategory,
                                onSortSelected = viewModel::selectSort,
                                onSearchToggle = { viewModel.toggleSearchVisible() },
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onProductClick = { productId ->
                                    navController.navigate(StoreRoutes.productDetail(productId))
                                },
                                onWishlistToggle = viewModel::toggleWishlist,
                                onQuickAdd = { product -> viewModel.addToCart(product) },
                                onOpenBag = { navController.navigateToTab(StoreRoutes.BAG) },
                            )
                        }

                        composable(StoreRoutes.SAVED) {
                            SavedScreen(
                                uiState = uiState,
                                onProductClick = { productId ->
                                    navController.navigate(StoreRoutes.productDetail(productId))
                                },
                                onMoveToBag = { product -> viewModel.addToCart(product) },
                                onRemoveSaved = viewModel::toggleWishlist,
                                onBrowseShop = { navController.navigateToTab(StoreRoutes.SHOP) },
                            )
                        }

                        composable(StoreRoutes.BAG) {
                            BagScreen(
                                uiState = uiState,
                                onProductClick = { productId ->
                                    navController.navigate(StoreRoutes.productDetail(productId))
                                },
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onApplyPromo = viewModel::applyPromoCode,
                                onClearPromo = viewModel::clearPromoCode,
                                onCheckoutClick = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.navigate(StoreRoutes.CHECKOUT)
                                },
                                onBrowseShop = { navController.navigateToTab(StoreRoutes.SHOP) },
                            )
                        }

                        composable(StoreRoutes.ORDERS) {
                            OrdersScreen(
                                uiState = uiState,
                                onReorder = { order ->
                                    viewModel.reorder(order)
                                    navController.navigateToTab(StoreRoutes.BAG)
                                },
                                onBrowseShop = { navController.navigateToTab(StoreRoutes.SHOP) },
                            )
                        }

                        composable(
                            route = StoreRoutes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId")
                            val product = uiState.allProducts.firstOrNull { it.id == productId }
                            ProductDetailScreen(
                                product = product,
                                isWishlisted = product != null && product.id in uiState.wishlistIds,
                                onBack = { navController.popBackStack() },
                                onWishlistToggle = viewModel::toggleWishlist,
                                onAddToCart = { prod, color, qty ->
                                    viewModel.addToCart(prod, color, qty)
                                },
                            )
                        }

                        composable(StoreRoutes.CHECKOUT) {
                            CheckoutScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSelectDelivery = viewModel::selectDeliveryMethod,
                                onSelectPayment = viewModel::selectPaymentOption,
                                onPlaceOrder = viewModel::placeOrder,
                                onOrderDoneViewOrders = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.popBackStack(StoreRoutes.SHOP, inclusive = false)
                                    navController.navigateToTab(StoreRoutes.ORDERS)
                                },
                                onOrderDoneContinueShopping = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.popBackStack(StoreRoutes.SHOP, inclusive = false)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
) {
    BadgedBox(
        badge = {
            if (badgeCount > 0) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(text = "$badgeCount")
                }
            }
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
        )
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
