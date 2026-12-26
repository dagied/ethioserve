package com.example.ethioserve.feature_customer.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ethioserve.R
import com.example.ethioserve.core.ui.components.EmptyState
import com.example.ethioserve.core.ui.components.ErrorState
import com.example.ethioserve.core.ui.components.LoadingState
import com.example.ethioserve.core.ui.components.ProviderCard
import com.example.ethioserve.core.util.Constants
import com.example.ethioserve.feature_customer.presentation.CustomerViewModel

@Composable
fun SearchScreen(
    viewModel: CustomerViewModel,
    initialCategory: String?,
    initialTown: String?,
    onProviderClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.searchState.collectAsState()

    LaunchedEffect(initialCategory, initialTown) {
        val cat = if (!initialCategory.isNullOrBlank()) initialCategory else "All Categories"
        val town = if (!initialTown.isNullOrBlank()) initialTown else "All Towns"
        viewModel.searchProviders(query = "", town = town, category = cat)
    }

    val towns = listOf("All Towns") + Constants.ETHIOPIAN_TOWNS
    val categories = listOf("All Categories") + Constants.SERVICE_CATEGORIES

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_search),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Search Input Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.searchProviders(query = it) },
            placeholder = { Text(stringResource(R.string.home_search_placeholder)) },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchProviders(query = "") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Town Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(towns) { town ->
                val selected = uiState.selectedTown.equals(town, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.searchProviders(town = town) },
                    label = { Text(town) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(categories) { cat ->
                val selected = uiState.selectedCategory.equals(cat, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.searchProviders(category = cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Results Section
        when {
            uiState.isLoading -> {
                LoadingState()
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.searchProviders() }
                )
            }
            uiState.providers.isEmpty() -> {
                EmptyState(
                    title = stringResource(R.string.no_providers_found),
                    message = stringResource(R.string.no_providers_desc)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(uiState.providers) { provider ->
                        ProviderCard(
                            id = provider.id,
                            name = provider.name,
                            category = provider.category,
                            town = provider.town,
                            rating = provider.rating,
                            reviewCount = provider.reviewCount,
                            priceRange = provider.priceRange,
                            avatarUrl = provider.avatarUrl,
                            phone = provider.phone,
                            onClick = { onProviderClick(provider.id) }
                        )
                    }
                }
            }
        }
    }
}
