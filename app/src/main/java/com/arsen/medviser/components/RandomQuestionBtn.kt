package com.arsen.medviser.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.arsen.medviser.R

@Composable
fun RandomQuestionBtn(){
    FloatingActionButton(
        onClick = {
            // TODO: Գրել գործողությունը (օրինակ՝ պատահական հարց բացել)
        },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_dice),
            contentDescription = "Պատահական հարց"
        )
    }
}