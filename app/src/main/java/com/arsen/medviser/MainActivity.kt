package com.arsen.medviser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.models.view.NetworkModule
import com.arsen.medviser.models.view.ThemeViewModel
import com.arsen.medviser.ui.theme.MedviserTheme

class MainActivity : ComponentActivity() {
    private val themeViewModel: ThemeViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userDarkPreference by themeViewModel.isDarkTheme.collectAsState()
            val isDarkTheme = userDarkPreference ?: isSystemInDarkTheme()
            MedviserTheme (darkTheme = isDarkTheme) {
                MedviserApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun MedviserApp() {
    val authViewClient = remember {
        AuthViewClient(NetworkModule.retrofit)
    }
    LaunchedEffect(authViewClient) {
        authViewClient.refreshSession()
    }
    Surface (
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Navigation(authViewClient)
    }
}