package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.AddressApi
import village.xuhh.`fun`.model.Address

class AddressViewModel(
    private val addressApi: AddressApi
) : ViewModel() {

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadAddresses() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = addressApi.getAddresses()
                if (response.isSuccess && response.data != null) {
                    _addresses.value = response.data
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addAddress(address: Address, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val response = addressApi.addAddress(address)
                if (response.isSuccess) {
                    loadAddresses()
                    onSuccess?.invoke()
                } else {
                    _error.value = response.message
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateAddress(id: Long, address: Address, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val response = addressApi.updateAddress(id, address)
                if (response.isSuccess) {
                    loadAddresses()
                    onSuccess?.invoke()
                } else {
                    _error.value = response.message
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun deleteAddress(id: Long) {
        viewModelScope.launch {
            try {
                addressApi.deleteAddress(id)
                loadAddresses()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun setDefault(id: Long) {
        viewModelScope.launch {
            try {
                addressApi.setDefault(id)
                loadAddresses()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
