package com.example.ethioserve.feature_provider.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review
import com.example.ethioserve.feature_provider.domain.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProviderProfileUiState(
    val profile: ProviderProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSaveSuccess: Boolean = false
)

data class IncomingRequestsUiState(
    val requests: List<Booking> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ProviderReviewsUiState(
    val reviews: List<Review> = emptyList(),
    val averageRating: Double = 0.0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class SettingsUiState(
    val userName: String = "",
    val userPhone: String = "",
    val activeRole: String = "CUSTOMER",
    val languageCode: String = "en",
    val isDarkMode: Boolean = false
)

@HiltViewModel
class ProviderViewModel @Inject constructor(
    private val providerRepository: ProviderRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProviderProfileUiState())
    val profileState: StateFlow<ProviderProfileUiState> = _profileState.asStateFlow()

    private val _requestsState = MutableStateFlow(IncomingRequestsUiState())
    val requestsState: StateFlow<IncomingRequestsUiState> = _requestsState.asStateFlow()

    private val _reviewsState = MutableStateFlow(ProviderReviewsUiState())
    val reviewsState: StateFlow<ProviderReviewsUiState> = _reviewsState.asStateFlow()

    private val _settingsState = MutableStateFlow(SettingsUiState())
    val settingsState: StateFlow<SettingsUiState> = _settingsState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            val name = userPreferences.loggedInUserName.firstOrNull() ?: "EthioServe User"
            val phone = userPreferences.loggedInUserPhone.firstOrNull() ?: ""
            val role = userPreferences.activeRole.firstOrNull() ?: "CUSTOMER"
            val lang = userPreferences.languageCode.firstOrNull() ?: "en"
            val dark = userPreferences.isDarkMode.firstOrNull() ?: false

            _settingsState.value = SettingsUiState(
                userName = name,
                userPhone = phone,
                activeRole = role,
                languageCode = lang,
                isDarkMode = dark
            )
        }
    }

    fun loadProviderProfile() {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, errorMessage = null)
            val userId = userPreferences.loggedInUserId.firstOrNull() ?: "usr_prov_1"
            when (val res = providerRepository.getProviderProfile(userId)) {
                is Resource.Success -> {
                    _profileState.value = _profileState.value.copy(isLoading = false, profile = res.data)
                }
                is Resource.Error -> {
                    _profileState.value = _profileState.value.copy(isLoading = false, errorMessage = res.message)
                }
                else -> {}
            }
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        town: String,
        category: String,
        skills: List<String>,
        bio: String,
        hourlyRate: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val current = _profileState.value.profile ?: return@launch
            _profileState.value = _profileState.value.copy(isLoading = true, errorMessage = null, isSaveSuccess = false)

            val updated = current.copy(
                name = name,
                phone = phone,
                town = town,
                category = category,
                skills = skills,
                bio = bio,
                hourlyRate = hourlyRate,
                priceRange = "${hourlyRate.toInt()} ETB / hr"
            )

            when (val res = providerRepository.updateProviderProfile(updated)) {
                is Resource.Success -> {
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        profile = res.data,
                        isSaveSuccess = true
                    )
                    loadSettings()
                    onSuccess()
                }
                is Resource.Error -> {
                    _profileState.value = _profileState.value.copy(isLoading = false, errorMessage = res.message)
                }
                else -> {}
            }
        }
    }

    fun loadIncomingRequests() {
        viewModelScope.launch {
            _requestsState.value = _requestsState.value.copy(isLoading = true, errorMessage = null)
            val currentProfileId = _profileState.value.profile?.id ?: "prov_1"
            when (val res = providerRepository.getIncomingRequests(currentProfileId)) {
                is Resource.Success -> {
                    _requestsState.value = _requestsState.value.copy(isLoading = false, requests = res.data)
                }
                is Resource.Error -> {
                    _requestsState.value = _requestsState.value.copy(isLoading = false, errorMessage = res.message)
                }
                else -> {}
            }
        }
    }

    fun acceptBooking(bookingId: String) {
        viewModelScope.launch {
            when (providerRepository.acceptBooking(bookingId)) {
                is Resource.Success -> loadIncomingRequests()
                else -> {}
            }
        }
    }

    fun rejectBooking(bookingId: String) {
        viewModelScope.launch {
            when (providerRepository.rejectBooking(bookingId)) {
                is Resource.Success -> loadIncomingRequests()
                else -> {}
            }
        }
    }

    fun markBookingCompleted(bookingId: String) {
        viewModelScope.launch {
            when (providerRepository.markBookingCompleted(bookingId)) {
                is Resource.Success -> loadIncomingRequests()
                else -> {}
            }
        }
    }

    fun loadReceivedReviews() {
        viewModelScope.launch {
            _reviewsState.value = _reviewsState.value.copy(isLoading = true, errorMessage = null)
            val currentProfileId = _profileState.value.profile?.id ?: "prov_1"
            when (val res = providerRepository.getReceivedReviews(currentProfileId)) {
                is Resource.Success -> {
                    val reviews = res.data
                    val avg = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
                    _reviewsState.value = _reviewsState.value.copy(
                        isLoading = false,
                        reviews = reviews,
                        averageRating = (Math.round(avg * 10.0) / 10.0),
                        totalCount = reviews.size
                    )
                }
                is Resource.Error -> {
                    _reviewsState.value = _reviewsState.value.copy(isLoading = false, errorMessage = res.message)
                }
                else -> {}
            }
        }
    }

    fun switchRole(newRole: String) {
        viewModelScope.launch {
            userPreferences.setActiveRole(newRole)
            loadSettings()
        }
    }

    fun changeLanguage(lang: String) {
        viewModelScope.launch {
            userPreferences.setLanguage(lang)
            loadSettings()
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
            loadSettings()
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            userPreferences.clearSession()
            onLoggedOut()
        }
    }
}
