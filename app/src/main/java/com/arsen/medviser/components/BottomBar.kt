package com.arsen.medviser.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.arsen.medviser.R

data class BottomNavigationItem(
    val title: String,
    val selectedIcon: Int,
    val unselectedIcon: Int,
)

@Composable
fun BottomNavbar(
    selectedItemIndex: Int,
    onItemClick: (Int) -> Unit,
    onRandomClick: () -> Unit
) {
    val items = listOf(
        BottomNavigationItem(
            title = "Գլխավոր",
            selectedIcon = R.drawable.ic_home_filled,
            unselectedIcon = R.drawable.ic_home_outlined,
        ),
        BottomNavigationItem(
            title = "Հարցեր",
            selectedIcon = R.drawable.ic_text_snippet_filled,
            unselectedIcon = R.drawable.ic_text_snippet_outlined,
        ),
        BottomNavigationItem(
            title = "Ձեռքբերումներ",
            selectedIcon = R.drawable.ic_trophy_filled,
            unselectedIcon = R.drawable.ic_trophy_outlined,
        ),
        BottomNavigationItem(
            title = "Կարգավորումներ",
            selectedIcon = R.drawable.ic_settings_filled,
            unselectedIcon = R.drawable.ic_settings_outlined,
        )
    )

    FlexibleBottomAppBar(
        horizontalArrangement = Arrangement.SpaceAround,
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        IconButton(onClick = { onItemClick(0) }) {
            Icon(
                painter = painterResource(if (selectedItemIndex == 0) items[0].selectedIcon else items[0].unselectedIcon),
                contentDescription = items[0].title,
                tint = if (selectedItemIndex == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { onItemClick(1) }) {
            Icon(
                painter = painterResource(if (selectedItemIndex == 1) items[1].selectedIcon else items[1].unselectedIcon),
                contentDescription = items[1].title,
                tint = if (selectedItemIndex == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FilledIconButton(
            onClick = onRandomClick,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_dice),
                contentDescription = "Պատահական հարց"
            )
        }
        IconButton(onClick = { onItemClick(2) }) {
            Icon(
                painter = painterResource(if (selectedItemIndex == 2) items[2].selectedIcon else items[2].unselectedIcon),
                contentDescription = items[2].title,
                tint = if (selectedItemIndex == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { onItemClick(3) }) {
            Icon(
                painter = painterResource(if (selectedItemIndex == 3) items[3].selectedIcon else items[3].unselectedIcon),
                contentDescription = items[3].title,
                tint = if (selectedItemIndex == 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}