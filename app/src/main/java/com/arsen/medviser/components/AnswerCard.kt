package com.arsen.medviser.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsen.medviser.R

enum class AnswerStatus(val value: String){
    NO_ANSWER(""),
    CORRECT("correct"),
    WRONG("wrong"),
}

@Composable
fun AnswerCard(
    optionLetter: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    status: AnswerStatus = AnswerStatus.NO_ANSWER,
    enabled: Boolean = true,
    isExam: Boolean = false
) {
    val visibleStatus = if (isExam) AnswerStatus.NO_ANSWER else status
    val containerColor = when (visibleStatus) {
        AnswerStatus.CORRECT -> MaterialTheme.colorScheme.primaryContainer
        AnswerStatus.WRONG -> MaterialTheme.colorScheme.errorContainer
        AnswerStatus.NO_ANSWER -> if (isSelected)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val contentColor = when (visibleStatus) {
        AnswerStatus.CORRECT -> MaterialTheme.colorScheme.onPrimaryContainer
        AnswerStatus.WRONG -> MaterialTheme.colorScheme.onErrorContainer
        AnswerStatus.NO_ANSWER -> if (isSelected)
            MaterialTheme.colorScheme.onPrimaryContainer
        else
            MaterialTheme.colorScheme.onSurface
    }
    Card(
        enabled = enabled,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (visibleStatus) {
                AnswerStatus.CORRECT -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Correct",
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                }
                AnswerStatus.WRONG -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wrong),
                        contentDescription = "Wrong",
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                }
                else -> {
                    Text(
                        text = optionLetter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (isSelected) contentColor else MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = text,
                fontSize = 15.sp,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}