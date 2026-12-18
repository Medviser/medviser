package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val currentUser = authViewClient.currentUser
    val isSubmitting = authViewClient.isSubmitting

    var firstName by remember(currentUser) {
        mutableStateOf(
            currentUser?.firstName
                .orEmpty()
                .ifBlank {
                    currentUser?.name
                        .orEmpty()
                        .substringBefore(" ")
                }
        )
    }

    var lastName by remember(currentUser) {
        mutableStateOf(
            currentUser?.lastName
                .orEmpty()
                .ifBlank {
                    currentUser?.name
                        .orEmpty()
                        .substringAfter(" ", "")
                }
        )
    }

    var specialty by remember(currentUser) {
        mutableStateOf(currentUser?.specialty.orEmpty())
    }

    var professionalStatus by remember(currentUser) {
        mutableStateOf(currentUser?.professionalStatus.orEmpty())
    }

    var workplace by remember(currentUser) {
        mutableStateOf(currentUser?.workplace.orEmpty())
    }

    var registryNumber by remember(currentUser) {
        mutableStateOf(currentUser?.registryNumber.orEmpty())
    }

    LaunchedEffect(Unit) {
        authViewClient.clearMessages()
        authViewClient.refreshSession()
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Ձեր պրոֆիլը",
                navController = navController,
                authViewClient = authViewClient
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            if (currentUser == null) {

                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Դուք մուտք չեք գործել հաշիվ",
                                modifier = Modifier.weight(1f)
                            )

                            TextButton(
                                onClick = {
                                    navController.navigate(
                                        Screen.AuthScreen.route
                                    )
                                }
                            ) {
                                Text("Մուտք")
                            }
                        }
                    }
                }

            } else {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(32.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.name
                                    .take(1)
                                    .uppercase()
                                    .ifBlank { "?" },
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }

                    Column {
                        Text(
                            text = currentUser.name,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = currentUser.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                ProfileInput(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = "Անուն *",
                    enabled = !isSubmitting
                )

                ProfileInput(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = "Ազգանուն *",
                    enabled = !isSubmitting
                )

                OutlinedTextField(
                    value = currentUser.email,
                    onValueChange = {},
                    label = { Text("Էլ․ փոստ") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    supportingText = {
                        Text("Էլ․ փոստի փոփոխությունն առայժմ հասանելի չէ")
                    }
                )

                ProfileInput(
                    value = specialty,
                    onValueChange = { specialty = it },
                    label = "Մասնագիտություն",
                    enabled = !isSubmitting
                )

                ProfileInput(
                    value = professionalStatus,
                    onValueChange = { professionalStatus = it },
                    label = "Մասնագիտական կարգավիճակ",
                    enabled = !isSubmitting
                )

                ProfileInput(
                    value = workplace,
                    onValueChange = { workplace = it },
                    label = "Աշխատավայր",
                    enabled = !isSubmitting
                )

                ProfileInput(
                    value = registryNumber,
                    onValueChange = { registryNumber = it },
                    label = "Բուժաշխատողների ռեգիստրի համար",
                    enabled = !isSubmitting
                )

                authViewClient.errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                authViewClient.infoMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        authViewClient.updateProfile(
                            firstName = firstName,
                            lastName = lastName,
                            specialty = specialty,
                            professionalStatus = professionalStatus,
                            workplace = workplace,
                            registryNumber = registryNumber
                        )
                    },
                    enabled = !isSubmitting &&
                            firstName.isNotBlank() &&
                            lastName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isSubmitting) {
                            "Փոփոխությունները պահպանվում են…"
                        } else {
                            "Պահպանել փոփոխությունները"
                        },
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}