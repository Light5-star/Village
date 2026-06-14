package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.CartApi
import village.xuhh.`fun`.model.CartItem

class CartViewModel(
    private val cartApi: CartApi
) : ViewModel() {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _cartCount = MutableStateFlow(0)
    val cartCount: StateFlow<Int> = _cartCount.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadCart() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = cartApi.getCart()
                if (response.isSuccess && response.data != null) {
                    _items.value = response.data
                    _cartCount.value = response.data.size
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToCart(productId: Long, quantity: Int = 1, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val response = cartApi.addToCart(productId, quantity)
                if (response.isSuccess) {
                    loadCart()
                    onSuccess?.invoke()
                } else {
                    _error.value = response.message
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            try {
                val response = cartApi.updateCartItem(productId, quantity)
                if (response.isSuccess) loadCart()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun removeItems(productIds: List<Long>) {
        viewModelScope.launch {
            try {
                cartApi.removeItems(productIds)
                loadCart()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            try {
                cartApi.clearCart()
                loadCart()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun loadCartCount() {
        viewModelScope.launch {
            try {
                val response = cartApi.getCartCount()
                if (response.isSuccess && response.data != null) {
                    _cartCount.value = response.data
                }
            } catch (_: Exception) {
            }
        }
    }
}
