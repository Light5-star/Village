package village.xuhh.`fun`.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import village.xuhh.`fun`.api.HomeApi
import village.xuhh.`fun`.api.HomeData
import village.xuhh.`fun`.api.OverviewData

class HomeViewModel(
    private val homeApi: HomeApi
) : ViewModel() {

    private val _homeData = MutableStateFlow<HomeData?>(null)
    val homeData: StateFlow<HomeData?> = _homeData.asStateFlow()

    private val _overview = MutableStateFlow<OverviewData?>(null)
    val overview: StateFlow<OverviewData?> = _overview.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadHomeData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = homeApi.getHomeData()
                if (response.isSuccess) {
                    _homeData.value = response.data
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadOverview() {
        viewModelScope.launch {
            try {
                val response = homeApi.getOverview()
                if (response.isSuccess) {
                    _overview.value = response.data
                }
            } catch (_: Exception) {
                // Silent fail for overview
            }
        }
    }
}
