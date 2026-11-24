package com.arsen.medviser.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun AuthButton(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route
    val currentUser = authViewClient.currentUser

    LaunchedEffect(Unit) {
        if (currentUser == null && !authViewClient.isSubmitting) {
            authViewClient.refreshSession()
        }
    }

    IconButton(
        onClick = { navController.navigate(Screen.ProfileScreen.route) },
        enabled = currentRoute != Screen.ProfileScreen.route
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_profile),
            contentDescription = currentUser?.email ?: "User profile",
            modifier = Modifier.size(24.dp)
        )
    }

    if (currentUser != null) {
        IconButton(
            onClick = { authViewClient.logout() },
            enabled = !authViewClient.isSubmitting
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_logout),
                contentDescription = "Ելք (${currentUser.email ?: currentUser.id})",
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        IconButton(
            onClick = { navController.navigate(Screen.AuthScreen.route) },
            enabled = currentRoute != Screen.AuthScreen.route
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_login),
                contentDescription = "Նույնականացում",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}