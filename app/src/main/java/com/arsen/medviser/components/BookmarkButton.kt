package com.arsen.medviser.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.arsen.medviser.R

@Composable
fun QuestionBookmarkButton(
    isBookmarked: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(
        enabled = enabled,
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(
                if (isBookmarked) {
                    R.drawable.ic_bookmark_filled
                } else {
                    R.drawable.ic_bookmark
                }
            ),
            contentDescription = if (isBookmarked) {
                "Հեռացնել էջանիշը"
            } else {
                "Ավելացնել էջանիշ"
            },
            tint = if (isBookmarked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}