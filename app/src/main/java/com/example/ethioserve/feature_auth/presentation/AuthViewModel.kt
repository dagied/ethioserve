package com.example.ethioserve.feature_auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_auth.domain.model.User
import com.example.ethioserve.feature_auth.domain.model.UserRole
import com.example.ethioserve.feature_auth.domain.repository.AuthRepository
import com.example.ethioserve.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: User? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun checkSplashNavigation(onNavigate: (String) -> Unit) {
        viewModelScope.launch {
            val isOnboardingDone = authRepository.isOnboardingCompleted().firstOrNull() ?: false
            if (!isOnboardingDone) {
                onNavigate(Screen.Onboarding.route)
                return@launch
            }

            val user = authRepository.getCurrentUser().firstOrNull()
            if (user != null) {
                val route = if (user.role == UserRole.PROVIDER) {
                    Screen.IncomingRequests.route
                } else {
                    Screen.Home.route
                }
                onNavigate(route)
            } else {
                onNavigate(Screen.Login.route)
            }
        }
    }

    fun completeOnboarding(onFinished: () -> Unit) {
        viewModelScope.launch {
            authRepository.completeOnboarding()
            onFinished()
        }
    }

    fun login(phone: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.login(phone, password)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, currentUser = result.data)
                    onSuccess(result.data)
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun register(
        fullName: String,
        phone: String,
        password: String,
        role: UserRole,
        town: String?,
        onSuccess: (User) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.register(fullName, phone, password, role, town)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, currentUser = result.data)
                    onSuccess(result.data)
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun verifyOtp(phone: String, code: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.verifyOtp(phone, code)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
            onLoggedOut()
        }
    }
}
