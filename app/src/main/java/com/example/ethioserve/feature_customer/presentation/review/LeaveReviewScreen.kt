package com.example.ethioserve.feature_customer.presentation.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ethioserve.R
import com.example.ethioserve.core.ui.components.PrimaryButton
import com.example.ethioserve.core.ui.components.RatingStars
import com.example.ethioserve.feature_customer.presentation.CustomerViewModel

@Composable
fun LeaveReviewScreen(
    bookingId: String,
    providerId: String,
    viewModel: CustomerViewModel,
    onReviewSubmitted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.review_screen_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Text(
            text = stringResource(R.string.review_rating_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        RatingStars(
            rating = rating.toDouble(),
            isInteractive = true,
            onRatingChanged = { newRating -> rating = newRating },
            starSize = 36.dp,
            showScoreText = false
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text(stringResource(R.string.review_comment_label)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryButton(
            text = stringResource(R.string.btn_submit),
            isLoading = isSubmitting,
            onClick = {
                if (comment.isBlank()) {
                    errorMessage = "Please write a brief comment about your experience"
                    return@PrimaryButton
                }
                isSubmitting = true
                viewModel.submitReview(
                    bookingId = bookingId,
                    providerId = providerId,
                    rating = rating,
                    comment = comment,
                    onSuccess = {
                        isSubmitting = false
                        onReviewSubmitted()
                    },
                    onError = { err ->
                        isSubmitting = false
                        errorMessage = err
                    }
                )
            }
        )
    }
}
