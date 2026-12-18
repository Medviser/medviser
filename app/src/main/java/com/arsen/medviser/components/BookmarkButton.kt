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
    FilledIconButton (
        enabled = enabled,
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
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