package com.arsen.medviser.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import com.arsen.medviser.components.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.models.view.ThemeViewModel
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.core.content.edit

//import android.content.Context
//import androidx.core.net.toUri

@Composable
fun SettingsScreen(
    navController: NavController,
    themeViewModel: ThemeViewModel = viewModel(
        viewModelStoreOwner = LocalActivity.current as ComponentActivity
    ),
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()

    val userDarkPreference by themeViewModel.isDarkTheme.collectAsState()
    val isDarkTheme = userDarkPreference ?: isSystemInDarkTheme()

    LaunchedEffect(Unit) {
        if (authViewClient.currentUser == null && !authViewClient.isSubmitting) {
            authViewClient.refreshSession()
        }
    }

    val context = LocalContext.current
//    val packageName = context.packageName
//    val playStoreUrl = "https://play.google.com/store/apps/details?id=$packageName"

    val preferences = remember(context) {
        context.getSharedPreferences(
            "medviser_settings",
            Context.MODE_PRIVATE
        )
    }

//    var notificationsEnabled by remember {
//        mutableStateOf(
//            preferences.getBoolean("notifications_enabled", true)
//        )
//    }

    var soundsEnabled by remember {
        mutableStateOf(
            preferences.getBoolean("sounds_enabled", false)
        )
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    val currentUser = authViewClient.currentUser
    val isAuthenticated = currentUser != null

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
//            SettingsItem(
//                title = "Բաժանորդագրություն",
//                icon = painterResource(R.drawable.ic_subscription),
//                onClick = { navController.navigate(Screen.SubscriptionScreen.route) }
//            )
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
                title = "Ձայնային էֆեկտներ",
                icon = painterResource(R.drawable.ic_sound),
                trailingContent = {
                    Switch(
                        checked = soundsEnabled,
                        onCheckedChange = {
                            soundsEnabled = it
                            preferences.edit {
                                putBoolean("sounds_enabled", it)
                            }
                        }
                    )
                }
            )
//            SettingsItem(
//                title = "Ծանուցումներ",
//                icon = painterResource(R.drawable.ic_notifications),
//                trailingContent = {
//                    Switch(
//                        checked = notificationsEnabled,
//                        onCheckedChange = {
//                            notificationsEnabled = it
//
//                            preferences.edit()
//                                .putBoolean("notifications_enabled", it)
//                                .apply()
//                        }
//                    )
//                }
//            )
            HorizontalDivider(thickness = 2.dp)

            if (isAuthenticated) {
                SettingsItem(
                    title = "Անձնական էջ",
                    icon = painterResource(R.drawable.ic_profile),
                    onClick = {
                        navController.navigate(Screen.ProfileScreen.route)
                    }
                )

                SettingsItem(
                    title = "Վիճակագրություն",
                    icon = painterResource(R.drawable.ic_chart),
                    onClick = {
                        navController.navigate(Screen.StatsScreen.route)
                    }
                )

                SettingsItem(
                    title = "Փոխել գաղտնաբառը",
                    icon = painterResource(R.drawable.ic_lock),
                    onClick = {
                        navController.navigate(Screen.PassChangeScreen.route)
                    }
                )

                SettingsItem(
                    title = "Ելք (${currentUser.email})",
                    icon = painterResource(R.drawable.ic_logout),
                    onClick = {
                        if (!authViewClient.isSubmitting) {
                            authViewClient.logout()
                        }
                    }
                )
            } else {
                SettingsItem(
                    title = "Մուտք / Գրանցում",
                    icon = painterResource(R.drawable.ic_profile),
                    onClick = {
                        navController.navigate(Screen.AuthScreen.route)
                    }
                )
            }
            HorizontalDivider(thickness = 2.dp)
//            SettingsItem(
//                title = "Գնահատել հավելվածը",
//                icon = painterResource(R.drawable.ic_star),
//                onClick = {
//                    try {
//                        context.startActivity(
//                            Intent(
//                                Intent.ACTION_VIEW,
//                                "market://details?id=$packageName".toUri()
//                            )
//                        )
//                    } catch (_: ActivityNotFoundException) {
//                        context.startActivity(
//                            Intent(
//                                Intent.ACTION_VIEW,
//                                playStoreUrl.toUri()
//                            )
//                        )
//                    }
//                }
//            )
            SettingsItem(
                title = "Կապ մեզ հետ",
                icon = painterResource(R.drawable.ic_feedback),
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = "mailto:".toUri()
                        putExtra(
                            Intent.EXTRA_EMAIL,
                            arrayOf("YOUR_SUPPORT_EMAIL")
                        )
                        putExtra(Intent.EXTRA_SUBJECT, "Medviser — Հետադարձ կապ")
                    }

                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "Էլ․ փոստի հավելված չի գտնվել",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
            SettingsItem(
                title = "Հավելվածի մասին",
                icon = painterResource(R.drawable.ic_info),
                onClick = { navController.navigate(Screen.AboutScreen.route) }
            )
//            SettingsItem(
//                title = "Կիսվել հավելվածով",
//                icon = painterResource(R.drawable.ic_share),
//                onClick = {
//                    val intent = Intent(Intent.ACTION_SEND).apply {
//                        type = "text/plain"
//                        putExtra(
//                            Intent.EXTRA_TEXT,
//                            "Medviser — Բժշկական ուսուցման հավելված\n$playStoreUrl"
//                        )
//                    }
//                    context.startActivity(
//                        Intent.createChooser(intent, "Կիսվել Medviser-ով")
//                    )
//                }
//            )
            HorizontalDivider(thickness = 2.dp)
            FilledTonalButton(
                onClick = { showDeleteDialog = true },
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

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Ջնջե՞լ հաշիվը")
            },
            text = {
                Text(
                    "Հաշիվը և դրա հետ կապված տվյալները կջնջվեն։ Այս գործողությունը հնարավոր չէ հետարկել։"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        // TODO: Կանչել հաշվի ջնջման Backend API-ն
                    }
                ) {
                    Text(
                        text = "Ջնջել",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Չեղարկել")
                }
            }
        )
    }
}