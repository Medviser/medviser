package com.arsen.medviser.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.arsen.medviser.BuildConfig
import com.arsen.medviser.R
import com.arsen.medviser.components.Logomark
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.components.SettingsItem
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun AboutScreen(
    navController: NavController,
    authViewClient: AuthViewClient
){
    val scrollState = rememberScrollState()
    val version = BuildConfig.VERSION_NAME
    val appId = BuildConfig.APPLICATION_ID

    val context = LocalContext.current
    val playStoreUrl = "https://play.google.com/store/apps/details?id=$appId"

    Scaffold(
        topBar = {
            ScreenHeader(title = "Հավելվածի մասին", navController = navController, authViewClient = authViewClient)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Logomark()
                Text(
                    text = "v$version",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            }
            HorizontalDivider(thickness = 2.dp)
            Text(
                text="Medviser-ը մոբայլ հավելված է ՀՀ բուժաշխատողների համար։ Հիմնական նպատակը պատրաստումն է մասնագիտական գործունեության հավաստագրման թեստերին, որոնք թողարկում է ԱԱԻ-ի Մասնագիտական գործունեության հավաստագրման ազգային կենտրոնը (ՄԳՀԱԿ)։ Լրացուցիչ գործառույթներն են կլինիկական հաշվիչները, ուղեցույցները և մասնագիտական տեղեկատուն։",
                fontSize = 14.sp
            )
            HorizontalDivider(thickness = 2.dp)
            SettingsItem(
                title = "Գնահատել հավելվածը",
                icon = painterResource(R.drawable.ic_star),
                onClick = {
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "market://details?id=$appId".toUri()
                            )
                        )
                    } catch (_: ActivityNotFoundException) {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                playStoreUrl.toUri()
                            )
                        )
                    }
                }
            )
            SettingsItem(
                title = "Կապ մեզ հետ",
                icon = painterResource(R.drawable.ic_feedback),
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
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
                title = "Կիսվել հավելվածով",
                icon = painterResource(R.drawable.ic_share),
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Medviser — Բժշկական ուսուցման հավելված\n$playStoreUrl"
                        )
                    }
                    context.startActivity(
                        Intent.createChooser(intent, "Կիսվել Medviser-ով")
                    )
                }
            )
        }
    }
}