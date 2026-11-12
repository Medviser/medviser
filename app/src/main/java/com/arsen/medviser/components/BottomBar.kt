package com.arsen.medviser.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import com.arsen.medviser.BottomNavigationItem
import com.arsen.medviser.R

@Composable
fun BottomNavbar(){
    val items = listOf(
        BottomNavigationItem(
            title = "Գլխավոր",
            selectedIcon = R.drawable.ic_home_filled,
            unselectedIcon = R.drawable.ic_home_outlined,
            hasNews = false
        ),
        BottomNavigationItem(
            title = "Հարցեր",
            selectedIcon = R.drawable.ic_text_snippet_filled,
            unselectedIcon = R.drawable.ic_text_snippet_outlined,
            hasNews = false
        ),
        BottomNavigationItem(
            title = "Ձեռքբերումներ",
            selectedIcon = R.drawable.ic_trophy_filled,
            unselectedIcon = R.drawable.ic_trophy_outlined,
            hasNews = false
        ),
        BottomNavigationItem(
            title = "Կարգավորումներ",
            selectedIcon = R.drawable.ic_settings_filled,
            unselectedIcon = R.drawable.ic_settings_outlined,
            hasNews = false
        )
    )
    var selectedItemIndex by rememberSaveable {
        mutableStateOf(0)
    }
    NavigationBar() {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItemIndex==index,
                onClick = {
                    selectedItemIndex = index
                },
                label = {
                    Text(text = item.title)
                },
                alwaysShowLabel = false,
                icon = {
                    BadgedBox(
                        badge = {
                            if(item.hasNews){
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(if(index==selectedItemIndex){
                                item.selectedIcon
                            } else item.unselectedIcon),
                            contentDescription = item.title
                        )
                    }
                }
            )
        }
    }
}