package com.arsen.medviser.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.arsen.medviser.data.ErrorReportType

@Composable
fun ErrorReportDialog(
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (ErrorReportType, String) -> Unit
) {
    var selectedType by remember {
        mutableStateOf<ErrorReportType?>(null)
    }

    var reportText by remember {
        mutableStateOf("")
    }

    val isValid = selectedType != null &&
            reportText.trim().length in 5..2000

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) {
                onDismiss()
            }
        },

        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = !isSubmitting
        ),

        title = {
            Text("Հաղորդել սխալի մասին")
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Նշեք հարցում հայտնաբերված խնդիրը։",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Խնդրի տեսակը",
                    style = MaterialTheme.typography.titleSmall
                )

                Column(
                    modifier = Modifier.selectableGroup()
                ) {
                    ErrorReportType.entries.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(
                                    selected = selectedType == type,
                                    enabled = !isSubmitting,
                                    role = Role.RadioButton,
                                    onClick = {
                                        selectedType = type
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = selectedType == type,
                                enabled = !isSubmitting,
                                onClick = null
                            )

                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reportText,

                    onValueChange = {
                        if (it.length <= 2000) {
                            reportText = it
                        }
                    },

                    label = {
                        Text("Խնդրի նկարագրությունը")
                    },

                    placeholder = {
                        Text("Նկարագրեք հայտնաբերված խնդիրը…")
                    },

                    supportingText = {
                        Text("${reportText.length} / 2000")
                    },

                    enabled = !isSubmitting,
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (isSubmitting) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },

        confirmButton = {
            Button(
                enabled = isValid && !isSubmitting,
                onClick = {
                    selectedType?.let { type ->
                        onSubmit(type, reportText.trim())
                    }
                }
            ) {
                Text(
                    if (isSubmitting) {
                        "Ուղարկվում է…"
                    } else {
                        "Ուղարկել"
                    }
                )
            }
        },

        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
                Text("Չեղարկել")
            }
        }
    )
}