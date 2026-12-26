package com.example.ethioserve.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethioserve.core.ui.theme.StatusAcceptedBg
import com.example.ethioserve.core.ui.theme.StatusAcceptedText
import com.example.ethioserve.core.ui.theme.StatusCancelledBg
import com.example.ethioserve.core.ui.theme.StatusCancelledText
import com.example.ethioserve.core.ui.theme.StatusCompletedBg
import com.example.ethioserve.core.ui.theme.StatusCompletedText
import com.example.ethioserve.core.ui.theme.StatusPendingBg
import com.example.ethioserve.core.ui.theme.StatusPendingText
import com.example.ethioserve.core.ui.theme.StatusRejectedBg
import com.example.ethioserve.core.ui.theme.StatusRejectedText

@Composable
fun StatusChip(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, displayLabel) = when (status.uppercase()) {
        "PENDING" -> Triple(StatusPendingBg, StatusPendingText, "Pending")
        "ACCEPTED" -> Triple(StatusAcceptedBg, StatusAcceptedText, "Accepted")
        "REJECTED" -> Triple(StatusRejectedBg, StatusRejectedText, "Rejected")
        "COMPLETED" -> Triple(StatusCompletedBg, StatusCompletedText, "Completed")
        "CANCELLED" -> Triple(StatusCancelledBg, StatusCancelledText, "Cancelled")
        else -> Triple(Color.LightGray, Color.DarkGray, status)
    }

    Box(
        modifier = modifier
            .background(color = bgColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = displayLabel,
            color = textColor,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
