package com.arsen.medviser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.arsen.medviser.ui.theme.MedviserTheme
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.RandomQuestionBtn
import com.arsen.medviser.ui.screens.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedviserTheme {
                MedviserApp()
            }
        }
    }
}

data class BottomNavigationItem(
    val title: String,
    val selectedIcon: Int,
    val unselectedIcon: Int,
    val hasNews: Boolean
)

@PreviewScreenSizes
@Composable
fun MedviserApp() {
    Surface (
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            floatingActionButton = {
                RandomQuestionBtn()
            },
            floatingActionButtonPosition = FabPosition.End,
            bottomBar = {
                BottomNavbar()
            }
        ) { innerPadding ->
            HomeScreen(
                innerPadding = innerPadding
            )
        }
    }
}