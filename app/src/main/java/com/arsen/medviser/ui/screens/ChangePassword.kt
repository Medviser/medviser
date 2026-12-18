package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun ChangePasswordScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var revokeOtherSessions by remember {
        mutableStateOf(true)
    }

    val isSubmitting = authViewClient.isSubmitting
    val currentUser = authViewClient.currentUser

    LaunchedEffect(Unit) {
        authViewClient.clearMessages()

        if (authViewClient.currentUser == null) {
            authViewClient.refreshSession()
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Փոխել գաղտնաբառը",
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
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Մուտք գործեք՝ գաղտնաբառը փոխելու համար")

                    Button(
                        onClick = {
                            navController.navigate(Screen.AuthScreen.route)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Մուտք")
                    }
                }
            } else {

                PasswordInput(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = "Ներկայիս գաղտնաբառը *",
                    enabled = !isSubmitting
                )

                PasswordInput(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "Նոր գաղտնաբառը *",
                    enabled = !isSubmitting
                )

                PasswordInput(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Կրկնել նոր գաղտնաբառը *",
                    enabled = !isSubmitting
                )

                Text(
                    text = "Նոր գաղտնաբառը պետք է պարունակի առնվազն 8 նիշ։",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment =
                        androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = revokeOtherSessions,
                        enabled = !isSubmitting,
                        onCheckedChange = {
                            revokeOtherSessions = it
                        }
                    )

                    Text("Դուրս գալ մյուս սարքերից")
                }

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

                Button(
                    onClick = {
                        authViewClient.changePassword(
                            currentPassword = currentPassword,
                            newPassword = newPassword,
                            confirmPassword = confirmPassword,
                            revokeOtherSessions = revokeOtherSessions,
                            onSuccess = {
                                currentPassword = ""
                                newPassword = ""
                                confirmPassword = ""
                            }
                        )
                    },
                    enabled = !isSubmitting &&
                            currentPassword.isNotEmpty() &&
                            newPassword.length >= 8 &&
                            newPassword == confirmPassword,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (isSubmitting) {
                            "Գաղտնաբառը փոխվում է…"
                        } else {
                            "Փոխել գաղտնաբառը"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true
) {
    var isVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),

        visualTransformation = if (isVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },

        trailingIcon = {
            IconButton(
                onClick = { isVisible = !isVisible }
            ) {
                Icon(
                    painter = painterResource(
                        if (isVisible) {
                            R.drawable.ic_visibility_off
                        } else {
                            R.drawable.ic_visibility
                        }
                    ),
                    contentDescription = if (isVisible) {
                        "Թաքցնել գաղտնաբառը"
                    } else {
                        "Ցուցադրել գաղտնաբառը"
                    }
                )
            }
        }
    )
}