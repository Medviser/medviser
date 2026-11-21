package com.arsen.medviser.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen

@Composable
fun AuthButton(navController: NavController){
    val currentRoute = navController.currentBackStackEntry?.destination?.route
//    IconButton(
//        onClick = {navController.navigate(Screen.ProfileScreen.route)},
//        enabled = currentRoute != Screen.ProfileScreen.route
//    ) {
//        Icon(
//            painter = painterResource(R.drawable.ic_profile),
//            contentDescription = "User profile",
//            modifier = Modifier.size(24.dp)
//        )
//    }
    IconButton(
        onClick = {navController.navigate(Screen.AuthScreen.route)},
        enabled = currentRoute != Screen.ProfileScreen.route
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_login),
            contentDescription = "Նույնականացում",
            modifier = Modifier.size(24.dp)
        )
    }
}