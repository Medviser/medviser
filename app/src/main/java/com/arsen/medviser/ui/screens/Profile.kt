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
    val scrollState = rememberScrollState()
    val currentUser = authViewClient.currentUser

    var fullName by remember { mutableStateOf("Անուն ազգանուն") }
    var phoneOrEmail by remember { mutableStateOf("name@example.com") }
    var profession by remember { mutableStateOf("Բժշկական ֆակուլտետի ուսանող") }
    var workplace by remember { mutableStateOf("") }
    var registryNumber by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (authViewClient.currentUser == null && !authViewClient.isSubmitting) {
            authViewClient.refreshSession()
        }
    }

    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            if (!user.name.isNullOrBlank()) {
                fullName = user.name
            }
            if (!user.email.isNullOrBlank()) {
                phoneOrEmail = user.email
            }
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(title = "Ձեր պրոֆիլը", navController = navController, authViewClient = authViewClient)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 12.dp,
                    end = 12.dp
                )
                .consumeWindowInsets(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            if (currentUser == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Դուք մուտք չեք գործել հաշիվ",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { navController.navigate(Screen.AuthScreen.route) }) {
                            Text("Մուտք")
                        }
                    }
                }
            }

//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Surface(
//                    modifier = Modifier.size(100.dp),
//                    shape = RoundedCornerShape(50.dp),
//                    color = MaterialTheme.colorScheme.primaryContainer
//                ) {
//                    Box(contentAlignment = Alignment.Center) {
//                        Text(
//                            text = if (fullName.isNotEmpty()) fullName.take(1).uppercase() else "A",
//                            style = MaterialTheme.typography.headlineLarge,
//                            color = MaterialTheme.colorScheme.onPrimaryContainer
//                        )
//                    }
//                }
//                TextButton(onClick = {
//                    // TODO: Փոխել պրոֆիլի նկարը (գալերիայից կամ կամերայից)
//                }) {
//                    Text("Փոխել նկարը")
//                }
//            }
//
//            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Հաշվի անուն *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = phoneOrEmail,
                onValueChange = { phoneOrEmail = it },
                label = { Text("Հեռախոսահամար կամ Էլ. փոստ *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = profession,
                onValueChange = { profession = it },
                label = { Text("Մասնագիտություն / Կարգավիճակ *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = workplace,
                onValueChange = { workplace = it },
                label = { Text("Աշխատավայր (կլինիկա / համալսարան)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = registryNumber,
                onValueChange = { registryNumber = it },
                label = { Text("Բուժաշխատողների ռեգիստրի համար") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // TODO: Պահպանել փոփոխությունները (ViewModel / Local Storage)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Պահպանել փոփոխությունները", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}