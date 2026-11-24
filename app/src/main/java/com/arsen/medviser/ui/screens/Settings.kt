package com.arsen.medviser.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.components.SettingsItem
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.models.view.ThemeViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    themeViewModel: ThemeViewModel = viewModel(
        viewModelStoreOwner = LocalActivity.current as ComponentActivity
    ),
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()
    var notificationsEnabled by remember { mutableStateOf(true) }

    val userDarkPreference by themeViewModel.isDarkTheme.collectAsState()
    val isDarkTheme = userDarkPreference ?: isSystemInDarkTheme()

    LaunchedEffect(Unit) {
        if (authViewClient.currentUser == null && !authViewClient.isSubmitting) {
            authViewClient.refreshSession()
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 4,
            )
        },
        topBar = {
            ScreenHeader(title = "Կարգավորումներ", navController = navController, authViewClient = authViewClient)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 12.dp,
                    end = 12.dp
                )
                .consumeWindowInsets(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            SettingsItem(
                title = "Բաժանորդագրություն",
                icon = painterResource(R.drawable.ic_subscription),
                onClick = {
                    // TODO: Բացել բաժանորդագրության էջ
                }
            )
            SettingsItem(
                title = "Լեզու",
                icon = painterResource(R.drawable.ic_language),
                onClick = {
                    // TODO: Բացել լեզվի պատուհան կամ էկրան
                }
            )
            SettingsItem(
                title = "Մութ ռեժիմ",
                icon = painterResource(R.drawable.ic_dark_mode),
                trailingContent = {
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = {
                            themeViewModel.toggleTheme(it)
                        }
                    )
                }
            )
            SettingsItem(
                title = "Ծանուցումներ",
                icon = painterResource(R.drawable.ic_notifications),
                trailingContent = {
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                }
            )
            HorizontalDivider(thickness = 2.dp)
            SettingsItem(
                title = "Անձնական էջ",
                icon = painterResource(R.drawable.ic_profile),
                onClick = { navController.navigate(Screen.ProfileScreen.route) }
            )
            SettingsItem(
                title = "Ձեռքբերումներ",
                icon = painterResource(R.drawable.ic_trophy_filled),
                onClick = { navController.navigate(Screen.AchievementScreen.route) }
            )
            SettingsItem(
                title = "Վիճակագրություն",
                icon = painterResource(R.drawable.ic_chart),
                onClick = { navController.navigate(Screen.StatsScreen.route) }
            )
            SettingsItem(
                title = "Փոխել գաղտնաբառը",
                icon = painterResource(R.drawable.ic_lock),
                onClick = { navController.navigate(Screen.PassChangeScreen.route) }
            )
            SettingsItem(
                title = if (authViewClient.currentUser != null) {
                    "Ելք (${authViewClient.currentUser?.email ?: authViewClient.currentUser?.name ?: ""})"
                } else {
                    "Ելք"
                },
                icon = painterResource(R.drawable.ic_logout),
                onClick = {
                    if (!authViewClient.isSubmitting) {
                        authViewClient.logout()
                    }
                }
            )
            HorizontalDivider(thickness = 2.dp)
            SettingsItem(
                title = "Գնահատել հավելվածը",
                icon = painterResource(R.drawable.ic_star),
                onClick = {
                    // TODO: Բացել Play Store
                }
            )
            SettingsItem(
                title = "Կապ մեզ հետ",
                icon = painterResource(R.drawable.ic_feedback),
                onClick = {
                    // TODO: Ուղարկել նամակ հեղինակին
                }
            )
            SettingsItem(
                title = "Հավելվածի մասին",
                icon = painterResource(R.drawable.ic_info),
                onClick = { navController.navigate(Screen.AboutScreen.route) }
            )
            SettingsItem(
                title = "Կիսվել հավելվածով",
                icon = painterResource(R.drawable.ic_share),
                onClick = {
                    // TODO: Գործարկել Share Intent
                }
            )
            HorizontalDivider(thickness = 2.dp)
            FilledTonalButton(
                onClick = {
                    // TODO: Ջնջել հաշիվը
                },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ջնջել հաշիվը")
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}