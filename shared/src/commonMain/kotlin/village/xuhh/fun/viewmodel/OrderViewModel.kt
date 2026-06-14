package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.OrderApi
import village.xuhh.`fun`.model.Order
import village.xuhh.`fun`.model.OrderStatistics

class OrderViewModel(
    private val orderApi: OrderApi
) : ViewModel() {

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _statistics = MutableStateFlow<OrderStatistics?>(null)
    val statistics: StateFlow<OrderStatistics?> = _statistics.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadOrders(orderStatus: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = orderApi.getOrders(orderStatus = orderStatus)
                if (response.isSuccess && response.data != null) {
                    _orders.value = response.data.records
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cancelOrder(id: Long, cancelReason: String? = null) {
        viewModelScope.launch {
            try {
                val response = orderApi.cancelOrder(id, cancelReason)
                if (response.isSuccess) loadOrders()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun confirmOrder(id: Long) {
        viewModelScope.launch {
            try {
                val response = orderApi.confirmOrder(id)
                if (response.isSuccess) loadOrders()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun loadStatistics() {
        viewModelScope.launch {
            try {
                val response = orderApi.getOrderStatistics()
                if (response.isSuccess) _statistics.value = response.data
            } catch (_: Exception) {
            }
        }
    }
}
