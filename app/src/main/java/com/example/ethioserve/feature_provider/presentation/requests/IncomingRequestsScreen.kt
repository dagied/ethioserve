package com.example.ethioserve.feature_provider.presentation.requests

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ethioserve.feature_provider.presentation.ProviderViewModel

@Composable
fun IncomingRequestsScreen(
    viewModel: ProviderViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.requestsState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadIncomingRequests()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.incoming_requests_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoading -> {
                LoadingState()
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage!!,
                    onRetry = { viewModel.loadIncomingRequests() }
                )
            }
            uiState.requests.isEmpty() -> {
                EmptyState(
                    title = stringResource(R.string.no_requests_title),
                    message = "Incoming booking requests from customers will appear here."
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.requests) { booking ->
                        RequestCardItem(
                            booking = booking,
                            onAccept = { viewModel.acceptBooking(booking.id) },
                            onReject = { viewModel.rejectBooking(booking.id) },
                            onMarkCompleted = { viewModel.markBookingCompleted(booking.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestCardItem(
    booking: Booking,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMarkCompleted: () -> Unit,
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
                        text = booking.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.customerPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StatusChip(status = booking.status.name)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Service Date: ${booking.serviceDate}",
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

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { PhoneDialer.dialPhoneNumber(context, booking.customerPhone) }) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = "Call Customer", tint = MaterialTheme.colorScheme.primary)
                }

                if (booking.status == BookingStatus.PENDING) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(text = stringResource(R.string.btn_reject))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    PrimaryButton(
                        text = stringResource(R.string.btn_accept),
                        onClick = onAccept,
                        modifier = Modifier.width(100.dp)
                    )
                }

                if (booking.status == BookingStatus.ACCEPTED) {
                    Spacer(modifier = Modifier.width(8.dp))
                    PrimaryButton(
                        text = stringResource(R.string.btn_mark_completed),
                        onClick = onMarkCompleted,
                        modifier = Modifier.width(180.dp)
                    )
                }
            }
        }
    }
}
