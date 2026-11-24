package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.ui.LoginContent
import com.arsen.medviser.ui.RegistrationContent

@Composable
fun AuthScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Մուտք", "Գրանցում")
    val isSubmitting = authViewClient.isSubmitting

    Scaffold(
        topBar = {
            Column {
                ScreenHeader(title = "Նույնականացում", navController = navController, authViewClient=authViewClient)
                PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            enabled = !isSubmitting,
                            onClick = {
                                if (selectedTabIndex != index) {
                                    authViewClient.clearMessages()
                                }
                                selectedTabIndex = index
                            },
                            text = {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTabIndex) {
                0 -> LoginContent(
                    innerPadding = innerPadding,
                    authViewClient = authViewClient,
                    onLoggedIn = { navController.popBackStack() }
                )
                1 -> RegistrationContent(
                    innerPadding = innerPadding,
                    authViewClient = authViewClient,
                    onEmailVerified = { selectedTabIndex = 0 }
                )
            }
        }
    }
}