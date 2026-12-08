package com.arsen.medviser.components

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsen.medviser.R
import com.arsen.medviser.data.QuestionDto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerSheet(
    question: QuestionDto,
    isCorrect: Boolean,
    onDismissRequest: () -> Unit,
    onClickContinue: () -> Unit,
    onReportError: ((String) -> Unit)? = null
) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    var showSourcesDialog by remember(question.id) {
        mutableStateOf(false)
    }

    var sourceError by remember(question.id) {
        mutableStateOf<String?>(null)
    }

    val correctOption = question.options.find {
        it.id == question.correctOptionId
    }

    val containerColor = if (isCorrect) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    val contentColor = if (isCorrect) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (isCorrect) {
                                R.drawable.ic_check
                            } else {
                                R.drawable.ic_wrong
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = contentColor
                    )

                    Text(
                        text = if (isCorrect) "Ճիշտ է" else "Սխալ է",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine(question.stem)
                                appendLine()

                                question.options.forEachIndexed { index, option ->
                                    appendLine("${index + 1}. ${option.text}")
                                }

                                appendLine()
                                append("Medviser")
                            }

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }

                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    "Կիսվել հարցով"
                                )
                            )
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = "Կիսվել հարցով",
                            tint = contentColor
                        )
                    }
                    if (onReportError != null) {
                        IconButton(
                            onClick = {
                                onReportError(question.id)
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_flag),
                                contentDescription = "Հաղորդել սխալի մասին",
                                tint = contentColor
                            )
                        }
                    }
                    if (question.sources.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                sourceError = null
                                showSourcesDialog = true
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.ic_text_snippet_filled
                                ),
                                contentDescription = "Աղբյուրներ",
                                tint = contentColor
                            )
                        }
                    }
                }
            }
            if (!isCorrect && correctOption != null) {
                Text(
                    text = "Ճիշտ պատասխան՝ ${correctOption.text}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            }
            if (!question.explanation.isNullOrBlank()) {
                Text(
                    text = question.explanation,
                    fontSize = 14.sp,
                    color = contentColor
                )
            }
            if (!question.note.isNullOrBlank()) {
                HorizontalDivider(
                    color = contentColor.copy(alpha = 0.2f)
                )

                Text(
                    text = "Նշում",
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )

                Text(
                    text = question.note,
                    fontSize = 14.sp,
                    color = contentColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        sheetState.hide()

                        if (!sheetState.isVisible) {
                            onClickContinue()
                        }
                    }
                },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(
                    containerColor = contentColor,
                    contentColor = containerColor
                )
            ) {
                Text("Հասկանալի է")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    if (showSourcesDialog) {
        AlertDialog(
            onDismissRequest = {
                showSourcesDialog = false
            },
            title = {
                Text("Աղբյուրներ")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    question.sources.forEach { source ->
                        TextButton(
                            onClick = {
                                try {
                                    require(
                                        source.url.startsWith(
                                            "https://",
                                            ignoreCase = true
                                        ) ||
                                                source.url.startsWith(
                                                    "http://",
                                                    ignoreCase = true
                                                )
                                    )

                                    uriHandler.openUri(source.url)
                                    showSourcesDialog = false
                                } catch (_: Exception) {
                                    sourceError =
                                        "Չհաջողվեց բացել աղբյուրը"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(source.title)
                        }
                    }

                    sourceError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSourcesDialog = false
                    }
                ) {
                    Text("Փակել")
                }
            }
        )
    }
}