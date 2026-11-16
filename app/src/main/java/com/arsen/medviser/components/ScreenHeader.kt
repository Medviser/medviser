package com.arsen.medviser.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun ScreenHeader(
    title: String,
    navController: NavController,
    backRoute: String = Screen.HomeScreen.route,
    description: String? = null
) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                overflow = TextOverflow.Ellipsis
            )
        },
        subtitle = {
            if(description!=null) {
                Text(description)
            }
        },
        navigationIcon = {
            IconButton(onClick = { navController.navigate(backRoute) }) {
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

@Composable
fun ScreenHeaderWithSearch(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    title: String,
    navController: NavController,
    backRoute: String = Screen.HomeScreen.route
) {
    var isSearchActive by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            if (isSearchActive) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Որոնել ռեսուրսներ...") },
                    leadingIcon = {
                        Icon(painter = painterResource(R.drawable.ic_search), contentDescription = "Search Icon")
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            } else {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = { navController.navigate(backRoute) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_prev),
                    contentDescription = "Վերադառնալ",
                )
            }
        },
        actions = {
            if (isSearchActive) {
                IconButton(onClick = {
                    onSearchQueryChange("")
                    isSearchActive = false
                }) {
                    Icon(painter = painterResource(R.drawable.ic_wrong), contentDescription = "Close Search")
                }
            } else {
                IconButton(onClick = { isSearchActive = true }) {
                    Icon(painter = painterResource(R.drawable.ic_search), contentDescription = "Open Search")
                }
            }
        }
    )
}