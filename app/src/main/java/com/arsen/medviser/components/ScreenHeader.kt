package com.arsen.medviser.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen

@Composable
fun ScreenHeader(title: String, navController: NavController) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = { navController.navigate(Screen.HomeScreen.route) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_prev),
                    contentDescription = "Վերադառնալ",
                )
            }
        },
        actions = {
            IconButton(
                onClick = {navController.navigate(Screen.ProfileScreen.route)},
                enabled = currentRoute != Screen.ProfileScreen.route
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_profile),
                    contentDescription = "User profile",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    )
}