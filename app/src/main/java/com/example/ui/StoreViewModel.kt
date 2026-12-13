package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItemWithProduct
import com.example.data.model.DeliveryMethod
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentOption
import com.example.data.model.ProductEntity
import com.example.data.model.PromoApplication
import com.example.data.model.SortOption
import com.example.data.model.StoreCategory
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class StoreUiState(
    val isLoading: Boolean = true,
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val featuredProducts: List<ProductEntity> = emptyList(),
    val selectedCategory: StoreCategory = StoreCategory.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val cartItems: List<CartItemWithProduct> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val wishlistProducts: List<ProductEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val appliedPromo: PromoApplication? = null,
    val promoError: String? = null,
    val selectedDelivery: DeliveryMethod = DeliveryMethod.STANDARD,
    val selectedPayment: PaymentOption = PaymentOption.CARD,
    val subtotalCents: Int = 0,
    val discountCents: Int = 0,
    val shippingCents: Int = 0,
    val totalCents: Int = 0,
    val freeShippingRemainingCents: Int = FREE_SHIPPING_THRESHOLD_CENTS,
    val totalCartItemCount: Int = 0,
    val lastPlacedOrder: OrderEntity? = null,
    val snackbarMessage: String? = null,
) {
    companion object {
        const val FREE_SHIPPING_THRESHOLD_CENTS = 15000
    }
}

private data class FilterPrefs(
    val selectedCategory: StoreCategory = StoreCategory.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
)

private data class CheckoutPrefs(
    val appliedPromo: PromoApplication? = null,
    val promoError: String? = null,
    val selectedDelivery: DeliveryMethod = DeliveryMethod.STANDARD,
    val selectedPayment: PaymentOption = PaymentOption.CARD,
    val lastPlacedOrder: OrderEntity? = null,
    val snackbarMessage: String? = null,
)

class StoreViewModel(
    private val repository: StoreRepository,
) : ViewModel() {

    private val filterPrefs = MutableStateFlow(FilterPrefs())
    private val checkoutPrefs = MutableStateFlow(CheckoutPrefs())

    init {
        viewModelScope.launch {
            repository.ensureCatalogSeeded()
        }
    }

    val uiState: StateFlow<StoreUiState> = combine(
        repository.products,
        repository.cartItems,
        repository.wishlistIds,
        repository.orders,
        combine(filterPrefs, checkoutPrefs) { f, c -> f to c },
    ) { products, cartEntities, wishlistIdList, orders, (filter, checkout) ->
        val productMap = products.associateBy { it.id }
        val wishlistSet = wishlistIdList.toSet()

        val query = filter.searchQuery.trim()
        val filtered = products
            .filter { product ->
                val matchesCategory = filter.selectedCategory == StoreCategory.ALL ||
                    product.category.equals(filter.selectedCategory.label, ignoreCase = true)
                val matchesSearch = query.isEmpty() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.subtitle.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
                matchesCategory && matchesSearch
            }
            .let { list ->
                when (filter.sortOption) {
                    SortOption.FEATURED -> list.sortedByDescending { it.isFeatured }
                    SortOption.PRICE_ASC -> list.sortedBy { it.priceCents }
                    SortOption.PRICE_DESC -> list.sortedByDescending { it.priceCents }
                    SortOption.TOP_RATED -> list.sortedByDescending { it.rating }
                }
            }

        val cartItemsWithProduct = cartEntities.mapNotNull { cartEntity ->
            productMap[cartEntity.productId]?.let { product ->
                CartItemWithProduct(cartItem = cartEntity, product = product)
            }
        }

        val subtotal = cartItemsWithProduct.sumOf { it.lineTotalCents }
        val discount = checkout.appliedPromo?.let { promo ->
            if (promo.percentOff > 0) ((subtotal * promo.percentOff) / 100.0).roundToInt() else 0
        } ?: 0

        val qualifiesFreeStandard = subtotal >= StoreUiState.FREE_SHIPPING_THRESHOLD_CENTS ||
            checkout.appliedPromo?.freeShipping == true
        val shipping = when {
            cartItemsWithProduct.isEmpty() -> 0
            checkout.selectedDelivery == DeliveryMethod.STANDARD && qualifiesFreeStandard -> 0
            else -> checkout.selectedDelivery.baseCostCents
        }
        val total = (subtotal - discount + shipping).coerceAtLeast(0)
        val remainingForFree = (StoreUiState.FREE_SHIPPING_THRESHOLD_CENTS - subtotal).coerceAtLeast(0)

        StoreUiState(
            isLoading = products.isEmpty(),
            allProducts = products,
            filteredProducts = filtered,
            featuredProducts = products.filter { it.isFeatured },
            selectedCategory = filter.selectedCategory,
            sortOption = filter.sortOption,
            searchQuery = filter.searchQuery,
            isSearchVisible = filter.isSearchVisible,
            cartItems = cartItemsWithProduct,
            wishlistIds = wishlistSet,
            wishlistProducts = products.filter { it.id in wishlistSet },
            orders = orders,
            appliedPromo = checkout.appliedPromo,
            promoError = checkout.promoError,
            selectedDelivery = checkout.selectedDelivery,
            selectedPayment = checkout.selectedPayment,
            subtotalCents = subtotal,
            discountCents = discount,
            shippingCents = shipping,
            totalCents = total,
            freeShippingRemainingCents = remainingForFree,
            totalCartItemCount = cartItemsWithProduct.sumOf { it.cartItem.quantity },
            lastPlacedOrder = checkout.lastPlacedOrder,
            snackbarMessage = checkout.snackbarMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoreUiState(),
    )

    fun selectCategory(category: StoreCategory) {
        filterPrefs.update { it.copy(selectedCategory = category) }
    }

    fun selectSort(sortOption: SortOption) {
        filterPrefs.update { it.copy(sortOption = sortOption) }
    }

    fun updateSearchQuery(query: String) {
        filterPrefs.update { it.copy(searchQuery = query) }
    }

    fun toggleSearchVisible(visible: Boolean? = null) {
        filterPrefs.update { current ->
            val next = visible ?: !current.isSearchVisible
            current.copy(
                isSearchVisible = next,
                searchQuery = if (!next) "" else current.searchQuery,
            )
        }
    }

    fun addToCart(product: ProductEntity, colorName: String? = null, quantity: Int = 1) {
        val resolvedColor = colorName ?: product.parsedColors().firstOrNull()?.name ?: "Standard"
        viewModelScope.launch {
            repository.addToCart(product.id, resolvedColor, quantity)
            checkoutPrefs.update {
                it.copy(snackbarMessage = "Added ${product.name} ($resolvedColor) to bag")
            }
        }
    }

    fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
        }
    }

    fun removeFromCart(cartItemId: Int, productName: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
            checkoutPrefs.update {
                it.copy(snackbarMessage = "Removed $productName from bag")
            }
        }
    }

    fun toggleWishlist(product: ProductEntity) {
        viewModelScope.launch {
            val saved = repository.toggleWishlist(product.id)
            checkoutPrefs.update {
                it.copy(
                    snackbarMessage = if (saved) {
                        "Saved ${product.name}"
                    } else {
                        "Removed ${product.name} from saved"
                    }
                )
            }
        }
    }

    fun applyPromoCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        val promo = when (code) {
            "ATELIER10" -> PromoApplication(
                code = "ATELIER10",
                description = "10% off your order",
                percentOff = 10,
            )
            "FREESHIP" -> PromoApplication(
                code = "FREESHIP",
                description = "Complimentary standard courier",
                freeShipping = true,
            )
            "STUDIO15" -> PromoApplication(
                code = "STUDIO15",
                description = "15% studio member discount",
                percentOff = 15,
            )
            else -> null
        }

        if (promo != null) {
            checkoutPrefs.update {
                it.copy(
                    appliedPromo = promo,
                    promoError = null,
                    snackbarMessage = "Promo ${promo.code} applied",
                )
            }
        } else {
            checkoutPrefs.update {
                it.copy(
                    promoError = "Code not recognized. Try ATELIER10 or FREESHIP.",
                )
            }
        }
    }

    fun clearPromoCode() {
        checkoutPrefs.update { it.copy(appliedPromo = null, promoError = null) }
    }

    fun selectDeliveryMethod(method: DeliveryMethod) {
        checkoutPrefs.update { it.copy(selectedDelivery = method) }
    }

    fun selectPaymentOption(option: PaymentOption) {
        checkoutPrefs.update { it.copy(selectedPayment = option) }
    }

    fun placeOrder(recipientName: String, shippingAddress: String) {
        val snapshot = uiState.value
        if (snapshot.cartItems.isEmpty()) return

        val encodedItems = snapshot.cartItems.joinToString(";;") { item ->
            val safeName = item.product.name.replace("|", " ").replace(";", " ")
            "${item.product.id}|$safeName|${item.cartItem.selectedColor}|${item.cartItem.quantity}|${item.product.priceCents}"
        }
        val orderNum = "ATL-${Random.nextInt(1040, 9999)}"
        val order = OrderEntity(
            orderNumber = orderNum,
            itemsEncoded = encodedItems,
            itemCount = snapshot.totalCartItemCount,
            subtotalCents = snapshot.subtotalCents,
            shippingCents = snapshot.shippingCents,
            discountCents = snapshot.discountCents,
            totalCents = snapshot.totalCents,
            promoCode = snapshot.appliedPromo?.code,
            recipientName = recipientName.trim(),
            shippingAddress = shippingAddress.trim(),
            deliveryMethod = snapshot.selectedDelivery.title,
            paymentLabel = snapshot.selectedPayment.title,
            status = "Confirmed",
        )

        viewModelScope.launch {
            val insertedId = repository.placeOrder(order)
            checkoutPrefs.update {
                it.copy(
                    appliedPromo = null,
                    promoError = null,
                    lastPlacedOrder = order.copy(orderId = insertedId),
                )
            }
        }
    }

    fun reorder(order: OrderEntity) {
        val items = order.parsedLineItems()
        if (items.isEmpty()) return
        viewModelScope.launch {
            items.forEach { summary ->
                repository.addToCart(summary.productId, summary.color, summary.quantity)
            }
            checkoutPrefs.update {
                it.copy(snackbarMessage = "Added ${order.itemCount} items from #${order.orderNumber} to bag")
            }
        }
    }

    fun clearLastPlacedOrder() {
        checkoutPrefs.update { it.copy(lastPlacedOrder = null) }
    }

    fun consumeSnackbar() {
        checkoutPrefs.update { it.copy(snackbarMessage = null) }
    }

    class Factory(private val repository: StoreRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StoreViewModel(repository) as T
        }
    }
}
