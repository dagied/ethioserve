package com.example.ethioserve.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ethioserve.core.ui.theme.AccentGold

@Composable
fun RatingStars(
    rating: Double,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    starSize: Dp = 18.dp,
    showScoreText: Boolean = true,
    reviewCount: Int? = null,
    isInteractive: Boolean = false,
    onRatingChanged: ((Int) -> Unit)? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val starIcon = when {
                isInteractive -> {
                    if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline
                }
                rating >= i -> Icons.Filled.Star
                rating >= i - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }

            Icon(
                imageVector = starIcon,
                contentDescription = null,
                tint = AccentGold,
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (isInteractive && onRatingChanged != null) {
                            Modifier.clickable { onRatingChanged(i) }
                        } else Modifier
                    )
            )
            if (i < maxStars) {
                Spacer(modifier = Modifier.width(2.dp))
            }
        }

        if (showScoreText) {
            Spacer(modifier = Modifier.width(6.dp))
            val text = if (reviewCount != null) {
                "%.1f (%d)".format(rating, reviewCount)
            } else {
                "%.1f".format(rating)
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}
