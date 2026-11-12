package com.arsen.medviser.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen

data class BottomNavigationItem(
    val title: String,
    val selectedIcon: Int,
    val unselectedIcon: Int,
    val route: String,
    val filled: Boolean,
)

@Composable
fun BottomNavbar(
    selectedItemIndex: Int = -1,
    navController: NavController
) {
    val items = listOf(
        BottomNavigationItem(
            title = "Գլխավոր",
            selectedIcon = R.drawable.ic_home_filled,
            unselectedIcon = R.drawable.ic_home_outlined,
            route = Screen.HomeScreen.route,
            filled = false
        ),
        BottomNavigationItem(
            title = "Հարցեր",
            selectedIcon = R.drawable.ic_text_snippet_filled,
            unselectedIcon = R.drawable.ic_text_snippet_outlined,
            route = Screen.QuestionScreen.route,
            filled = false
        ),
        BottomNavigationItem(
            title = "Պատահական հարց",
            selectedIcon = R.drawable.ic_dice,
            unselectedIcon = R.drawable.ic_dice,
            route = Screen.RandomQuestionScreen.route,
            filled = true
        ),
        BottomNavigationItem(
            title = "Ձեռքբերումներ",
            selectedIcon = R.drawable.ic_trophy_filled,
            unselectedIcon = R.drawable.ic_trophy_outlined,
            route = Screen.AchievementScreen.route,
            filled = false
        ),
        BottomNavigationItem(
            title = "Կարգավորումներ",
            selectedIcon = R.drawable.ic_settings_filled,
            unselectedIcon = R.drawable.ic_settings_outlined,
            route = Screen.SettingsScreen.route,
            filled = false
        )
    )

    FlexibleBottomAppBar(
        horizontalArrangement = Arrangement.SpaceAround,
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        items.forEachIndexed { index, item ->
            if (item.filled) {
                FilledIconButton(
                    onClick = { navController.navigate(item.route) },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(id = item.selectedIcon),
                        contentDescription = item.title
                    )
                }
            } else {
                IconButton(onClick = { navController.navigate(item.route) }) {
                    Icon(
                        painter = painterResource(if (selectedItemIndex == index) item.selectedIcon else item.unselectedIcon),
                        contentDescription = item.title,
                        tint = if (selectedItemIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}