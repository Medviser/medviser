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
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun BookmarksScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 3,
            )
        },
        topBar = {
            ScreenHeader(title = "Էջանիշներ", navController = navController, authViewClient = authViewClient)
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
            // TODO: Ստեղծել էջանիշների բովանդակությունը
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}