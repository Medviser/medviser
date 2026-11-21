package com.arsen.medviser.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.models.AuthViewModel

@Composable
fun AuthButton(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route
    val currentUser = authViewModel.currentUser

    LaunchedEffect(Unit) {
        if (currentUser == null && !authViewModel.isSubmitting) {
            authViewModel.refreshSession()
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
            onClick = { authViewModel.logout() },
            enabled = !authViewModel.isSubmitting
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