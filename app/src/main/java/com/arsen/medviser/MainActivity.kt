package com.arsen.medviser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.arsen.medviser.ui.theme.MedviserTheme
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.ui.screens.AchievementsScreen
import com.arsen.medviser.ui.screens.HomeScreen
import com.arsen.medviser.ui.screens.QuestionsScreen
import com.arsen.medviser.ui.screens.SettingsScreen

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

@PreviewScreenSizes
@Composable
fun MedviserApp() {
    var selectedItemIndex by rememberSaveable {
        mutableStateOf(0)
    }
    Surface (
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            bottomBar = {
                BottomNavbar(
                    selectedItemIndex = selectedItemIndex,
                    onItemClick = { index ->
                        selectedItemIndex = index
                    },
                    onRandomClick = { /*TODO: Ավելացնել ֆունկցիա մտնելու պատահական հարցի*/ }
                )
            }
        ) { innerPadding ->
            when (selectedItemIndex) {
                0 -> HomeScreen(modifier = Modifier.consumeWindowInsets(innerPadding))
                1 -> QuestionsScreen(modifier = Modifier.consumeWindowInsets(innerPadding))
                2 -> AchievementsScreen(modifier = Modifier.consumeWindowInsets(innerPadding))
                3 -> SettingsScreen(modifier = Modifier.consumeWindowInsets(innerPadding))
            }
        }
    }
}