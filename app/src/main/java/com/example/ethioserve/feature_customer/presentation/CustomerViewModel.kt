package com.example.ethioserve.feature_customer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.data.model.Resource
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.Category
import com.example.ethioserve.feature_customer.domain.model.ProviderProfile
import com.example.ethioserve.feature_customer.domain.model.Review
import com.example.ethioserve.feature_customer.domain.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<Category> = emptyList(),
    val topProviders: List<ProviderProfile> = emptyList(),
    val userName: String = "Customer"
)

data class SearchUiState(
    val searchQuery: String = "",
    val selectedTown: String = "All Towns",
    val selectedCategory: String = "All Categories",
    val providers: List<ProviderProfile> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ProviderDetailUiState(
    val provider: ProviderProfile? = null,
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class MyBookingsUiState(
    val bookings: List<Booking> = emptyList(),
    val selectedTab: String = "Active",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _providerDetailState = MutableStateFlow(ProviderDetailUiState())
    val providerDetailState: StateFlow<ProviderDetailUiState> = _providerDetailState.asStateFlow()

    private val _myBookingsState = MutableStateFlow(MyBookingsUiState())
    val myBookingsState: StateFlow<MyBookingsUiState> = _myBookingsState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true, errorMessage = null)
            val name = userPreferences.loggedInUserName.firstOrNull() ?: "Customer"
            _homeState.value = _homeState.value.copy(userName = name)

            when (val catRes = customerRepository.getCategories()) {
                is Resource.Success -> {
                    _homeState.value = _homeState.value.copy(categories = catRes.data)
                }
                is Resource.Error -> {
                    _homeState.value = _homeState.value.copy(errorMessage = catRes.message)
                }
                else -> {}
            }

            when (val provRes = customerRepository.getTopProviders()) {
                is Resource.Success -> {
                    _homeState.value = _homeState.value.copy(isLoading = false, topProviders = provRes.data)
                }
                is Resource.Error -> {
                    _homeState.value = _homeState.value.copy(isLoading = false, errorMessage = provRes.message)
                }
                else -> {}
            }
        }
    }

    fun searchProviders(query: String? = null, town: String? = null, category: String? = null) {
        viewModelScope.launch {
            val current = _searchState.value
            val q = query ?: current.searchQuery
            val t = town ?: current.selectedTown
            val c = category ?: current.selectedCategory

            _searchState.value = current.copy(
                searchQuery = q,
                selectedTown = t,
                selectedCategory = c,
                isLoading = true,
                errorMessage = null
            )

            when (val res = customerRepository.searchProviders(q, t, c)) {
                is Resource.Success -> {
                    _searchState.value = _searchState.value.copy(isLoading = false, providers = res.data)
                }
                is Resource.Error -> {
                    _searchState.value = _searchState.value.copy(isLoading = false, errorMessage = res.message)
                }
                is Resource.Loading -> {
                    _searchState.value = _searchState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun loadProviderDetails(providerId: String) {
        viewModelScope.launch {
            _providerDetailState.value = _providerDetailState.value.copy(isLoading = true, errorMessage = null)
            when (val res = customerRepository.getProviderDetails(providerId)) {
                is Resource.Success -> {
                    val reviewsRes = customerRepository.getProviderReviews(providerId)
                    val revs = if (reviewsRes is Resource.Success) reviewsRes.data else emptyList()
                    _providerDetailState.value = _providerDetailState.value.copy(
                        isLoading = false,
                        provider = res.data,
                        reviews = revs
                    )
                }
                is Resource.Error -> {
                    _providerDetailState.value = _providerDetailState.value.copy(isLoading = false, errorMessage = res.message)
                }
                is Resource.Loading -> {
                    _providerDetailState.value = _providerDetailState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun createBooking(
        providerId: String,
        serviceDate: String,
        address: String,
        description: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            when (val res = customerRepository.createBooking(providerId, serviceDate, address, description)) {
                is Resource.Success -> {
                    loadMyBookings()
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message)
                }
                else -> {}
            }
        }
    }

    fun loadMyBookings() {
        viewModelScope.launch {
            _myBookingsState.value = _myBookingsState.value.copy(isLoading = true, errorMessage = null)
            val currentUserId = userPreferences.loggedInUserId.firstOrNull() ?: ""
            when (val res = customerRepository.getCustomerBookings(currentUserId)) {
                is Resource.Success -> {
                    _myBookingsState.value = _myBookingsState.value.copy(isLoading = false, bookings = res.data)
                }
                is Resource.Error -> {
                    _myBookingsState.value = _myBookingsState.value.copy(isLoading = false, errorMessage = res.message)
                }
                is Resource.Loading -> {
                    _myBookingsState.value = _myBookingsState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun setMyBookingsTab(tab: String) {
        _myBookingsState.value = _myBookingsState.value.copy(selectedTab = tab)
    }

    fun cancelBooking(bookingId: String, onFinished: () -> Unit) {
        viewModelScope.launch {
            when (customerRepository.cancelBooking(bookingId)) {
                is Resource.Success -> {
                    loadMyBookings()
                    onFinished()
                }
                else -> {}
            }
        }
    }

    fun submitReview(
        bookingId: String,
        providerId: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            when (val res = customerRepository.submitReview(bookingId, providerId, rating, comment)) {
                is Resource.Success -> {
                    loadMyBookings()
                    onSuccess()
                }
                is Resource.Error -> {
                    onError(res.message)
                }
                else -> {}
            }
        }
    }
}
