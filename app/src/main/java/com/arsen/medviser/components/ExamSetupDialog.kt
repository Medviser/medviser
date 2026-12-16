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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arsen.medviser.ui.screens.SpecialtyUiItem

@Composable
fun ExamSetupDialog(
    specialties: List<SpecialtyUiItem>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onDismiss: () -> Unit,
    onStartExam: (String, Int) -> Unit
) {
    val availableSpecialties = specialties.filter {
        it.questions >= 20
    }

    var selectedSpecialtyId by remember {
        mutableStateOf<String?>(null)
    }

    var questionCount by remember {
        mutableIntStateOf(20)
    }

    val selectedSpecialty = availableSpecialties.find {
        it.id == selectedSpecialtyId
    }

    val availableQuestionCount =
        selectedSpecialty?.questions ?: 0

    val questionCounts = listOf(20, 50, 100)

    val canStart = !isLoading &&
            errorMessage == null &&
            selectedSpecialty != null &&
            questionCount <= availableQuestionCount

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Քննության կարգավորումներ")
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                when {
                    isLoading -> {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    errorMessage != null -> {
                        Text(
                            text = errorMessage,
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        FilledTonalButton(
                            onClick = onRetry
                        ) {
                            Text("Կրկին փորձել")
                        }
                    }

                    availableSpecialties.isEmpty() -> {
                        Text(
                            "Առնվազն 20 հարց ունեցող մասնագիտություն չի գտնվել"
                        )
                    }

                    else -> {
                        Text(
                            text = "Մասնագիտություն",
                            fontWeight = FontWeight.SemiBold
                        )

                        Column(
                            modifier = Modifier.selectableGroup()
                        ) {
                            availableSpecialties.forEach {
                                    specialty ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .selectable(
                                            selected =
                                                selectedSpecialtyId ==
                                                        specialty.id,

                                            role = Role.RadioButton,

                                            onClick = {
                                                selectedSpecialtyId =
                                                    specialty.id

                                                if (
                                                    questionCount >
                                                    specialty.questions
                                                ) {
                                                    questionCount = 20
                                                }
                                            }
                                        ),

                                    verticalAlignment =
                                        Alignment.CenterVertically,

                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected =
                                            selectedSpecialtyId ==
                                                    specialty.id,

                                        onClick = null
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = specialty.name
                                        )

                                        Text(
                                            text =
                                                "${specialty.questions} հարց",

                                            style =
                                                MaterialTheme.typography.bodySmall,

                                            color =
                                                MaterialTheme.colorScheme
                                                    .onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        Text(
                            text = "Հարցերի քանակ",
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            questionCounts.forEach { count ->

                                FilterChip(
                                    selected =
                                        questionCount == count,

                                    enabled =
                                        selectedSpecialty != null &&
                                                count <= availableQuestionCount,

                                    onClick = {
                                        questionCount = count
                                    },

                                    label = {
                                        Text(count.toString())
                                    },

                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        HorizontalDivider()

                        Text(
                            text = "Քննության պայմանները",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text("Հարցերի քանակ՝ $questionCount")
                        Text("Տևողություն՝ $questionCount րոպե")
                        Text("Անցողիկ շեմ՝ 70%")

                        Text(
                            text = "Ճիշտ պատասխանները և բացատրությունները " +
                                    "հասանելի կլինեն քննության ավարտից հետո.",

                            style =
                                MaterialTheme.typography.bodySmall,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },

        confirmButton = {
            Button(
                enabled = canStart,

                onClick = {
                    selectedSpecialty?.let { specialty ->
                        onStartExam(
                            specialty.id!!,
                            questionCount
                        )
                    }
                }
            ) {
                Text("Սկսել քննությունը")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Չեղարկել")
            }
        }
    )
}