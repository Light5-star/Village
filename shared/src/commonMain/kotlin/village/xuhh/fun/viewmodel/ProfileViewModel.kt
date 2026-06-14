package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.AuthApi
import village.xuhh.`fun`.api.TokenManager
import village.xuhh.`fun`.model.User
import village.xuhh.`fun`.model.UserUpdateRequest

class ProfileViewModel(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _profileUpdateSuccess = MutableStateFlow(false)
    val profileUpdateSuccess: StateFlow<Boolean> = _profileUpdateSuccess.asStateFlow()

    private val _passwordChangeSuccess = MutableStateFlow(false)
    val passwordChangeSuccess: StateFlow<Boolean> = _passwordChangeSuccess.asStateFlow()

    fun loadUserInfo() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = authApi.getUserInfo()
                if (response.isSuccess && response.data != null) {
                    _user.value = response.data
                }
            } catch (_: Exception) { }
            _isLoading.value = false
        }
    }

    fun updateProfile(realName: String?, email: String?, phone: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _profileUpdateSuccess.value = false
            try {
                val response = authApi.updateProfile(
                    UserUpdateRequest(realName = realName, email = email, phone = phone)
                )
                if (response.isSuccess) {
                    _profileUpdateSuccess.value = true
                    loadUserInfo()
                } else {
                    _error.value = response.message ?: "更新失败"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "网络错误"
            }
            _isLoading.value = false
        }
    }

    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _passwordChangeSuccess.value = false
            try {
                val response = authApi.changePassword(oldPassword, newPassword)
                if (response.isSuccess) {
                    _passwordChangeSuccess.value = true
                } else {
                    _error.value = response.message ?: "修改失败"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "网络错误"
            }
            _isLoading.value = false
        }
    }

    fun clearError() { _error.value = null }
    fun clearSuccess() {
        _profileUpdateSuccess.value = false
        _passwordChangeSuccess.value = false
    }
}
