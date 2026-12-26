package com.example.ethioserve.feature_customer.presentation.my_bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ethioserve.R
import com.example.ethioserve.core.ui.components.EmptyState
import com.example.ethioserve.core.ui.components.ErrorState
import com.example.ethioserve.core.ui.components.LoadingState
import com.example.ethioserve.core.ui.components.PrimaryButton
import com.example.ethioserve.core.ui.components.StatusChip
import com.example.ethioserve.core.util.PhoneDialer
import com.example.ethioserve.feature_customer.domain.model.Booking
import com.example.ethioserve.feature_customer.domain.model.BookingStatus
import com.example.ethioserve.feature_customer.presentation.CustomerViewModel

@Composable
fun MyBookingsScreen(
    viewModel: CustomerViewModel,
    onLeaveReviewClick: (bookingId: String, providerId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.myBookingsState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMyBookings()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.my_bookings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        val tabs = listOf("Active", "Past")
        val selectedIndex = if (uiState.selectedTab == "Active") 0 else 1

        TabRow(selectedTabIndex = selectedIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedIndex == index,
                    onClick = { viewModel.setMyBookingsTab(tabs[index]) },
                    text = { Text(if (title == "Active") stringResource(R.string.tab_active) else stringResource(R.string.tab_past)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            LoadingState()
            return
        }

        if (uiState.errorMessage != null) {
            ErrorState(
                message = uiState.errorMessage!!,
                onRetry = { viewModel.loadMyBookings() }
            )
            return
        }

        val filteredBookings = uiState.bookings.filter { booking ->
            if (uiState.selectedTab == "Active") {
                booking.status == BookingStatus.PENDING || booking.status == BookingStatus.ACCEPTED
            } else {
                booking.status == BookingStatus.COMPLETED || booking.status == BookingStatus.REJECTED || booking.status == BookingStatus.CANCELLED
            }
        }

        if (filteredBookings.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.no_bookings_title),
                message = stringResource(R.string.no_bookings_desc)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBookings) { booking ->
                    BookingCardItem(
                        booking = booking,
                        onCancelClick = { viewModel.cancelBooking(booking.id) {} },
                        onLeaveReviewClick = { onLeaveReviewClick(booking.id, booking.providerId) }
                    )
                }
            }
        }
    }
}

@Composable
fun BookingCardItem(
    booking: Booking,
    onCancelClick: () -> Unit,
    onLeaveReviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = booking.providerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.providerCategory} • ${booking.providerTown}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StatusChip(status = booking.status.name)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Date: ${booking.serviceDate}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Address: ${booking.address}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Issue: ${booking.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { PhoneDialer.dialPhoneNumber(context, booking.providerPhone) }) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = "Call Provider", tint = MaterialTheme.colorScheme.primary)
                }

                if (booking.status == BookingStatus.PENDING) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = onCancelClick) {
                        Text(text = stringResource(R.string.btn_cancel))
                    }
                }

                if (booking.status == BookingStatus.COMPLETED && !booking.hasReview) {
                    Spacer(modifier = Modifier.width(8.dp))
                    PrimaryButton(
                        text = stringResource(R.string.btn_leave_review),
                        onClick = onLeaveReviewClick,
                        modifier = Modifier.width(160.dp)
                    )
                }
            }
        }
    }
}
