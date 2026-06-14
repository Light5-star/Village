package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.AuthApi
import village.xuhh.`fun`.api.TokenManager
import village.xuhh.`fun`.model.*

class AuthViewModel(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: Boolean get() = tokenManager.isLoggedIn
    val currentUser: String? get() = tokenManager.username

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authApi.login(LoginRequest(username, password))
                if (response.isSuccess && response.data != null) {
                    val data = response.data
                    tokenManager.token = data.token
                    tokenManager.userId = data.id
                    tokenManager.username = data.username
                    tokenManager.userRole = data.role
                    _uiState.value = AuthUiState.Success(User(
                        id = data.id,
                        username = data.username,
                        role = data.role,
                        avatar = data.avatar,
                        email = data.email,
                        realName = data.realName
                    ))
                } else {
                    _uiState.value = AuthUiState.Error(response.message ?: "登录失败")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "网络错误")
            }
        }
    }

    fun register(username: String, password: String, email: String? = null) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authApi.register(RegisterRequest(username, password, email))
                if (response.isSuccess) {
                    _uiState.value = AuthUiState.RegisterSuccess
                } else {
                    _uiState.value = AuthUiState.Error(response.message ?: "注册失败")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "网络错误")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authApi.logout()
            } catch (_: Exception) {
                // Ignore logout API errors
            }
            tokenManager.clear()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Success(val user: User) : AuthUiState()
    data object RegisterSuccess : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
