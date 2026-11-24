package com.arsen.medviser.components

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arsen.medviser.R
import com.arsen.medviser.models.view.ThemeViewModel

@Composable
fun Logomark(themeViewModel: ThemeViewModel = viewModel(
     viewModelStoreOwner = LocalActivity.current as ComponentActivity
 )){
    val userDarkPreference by themeViewModel.isDarkTheme.collectAsState()
    val isDarkTheme = userDarkPreference ?: isSystemInDarkTheme()
    if(isDarkTheme){
        Image(
            painter = painterResource(id = R.drawable.logomark_white),
            contentDescription = "Medviser",
            modifier = Modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.logomark),
            contentDescription = "Medviser",
            modifier = Modifier
        )
    }
}