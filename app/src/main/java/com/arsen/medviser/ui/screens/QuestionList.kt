package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.CategoryCard
import com.arsen.medviser.components.QuestionStats
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun QuestionListScreen(navController: NavController, name: String?, authViewClient: AuthViewClient) {
    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 1,
            )
        },
        topBar = {
            ScreenHeader(
                title = name ?: "Բաժիններ",
                navController = navController,
                backRoute = Screen.CategoryScreen.route,
                authViewClient = authViewClient
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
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
                QuestionStats(
                    correct = 150,
                    wrong = 20,
                )
                CategoryCard(
                    title = "Բոլոր Հարցերը",
                    description = "պատասխանված է 120 / 324, ճիշտ է 87%",
                    onClick = { navController.navigate(Screen.QuestionScreen.route) }
                )
                CategoryCard(
                    title = "Մեծահասակներ",
                    description = "պատասխանված է 120 / 224, ճիշտ է 87%",
                    onClick = {
                        // TODO: Գնալ հարցեր "Մեծահասակներ" բաժնից
                        navController.navigate(Screen.QuestionScreen.route)
                    }
                )
                CategoryCard(
                    title = "Մանկաբուժություն",
                    description = "պատասխանված է 50 / 79, ճիշտ է 87%",
                    onClick = {
                        // TODO: Գնալ հարցեր "Մանկաբուժություն" բաժնից
                        navController.navigate(Screen.QuestionScreen.route)
                    }
                )
            }
        }
    }
}