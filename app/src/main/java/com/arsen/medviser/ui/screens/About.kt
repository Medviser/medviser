package com.arsen.medviser.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.BuildConfig
import com.arsen.medviser.R
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.components.SettingsItem

@Composable
fun AboutScreen(navController: NavController){
    val scrollState = rememberScrollState()
    val version = BuildConfig.VERSION_NAME
    val appId = BuildConfig.APPLICATION_ID
    Scaffold(
        topBar = {
            ScreenHeader(title = "Հավելվածի մասին", navController = navController)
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
                Image(
                    painter = painterResource(id = R.drawable.logomark),
                    contentDescription = "Medviser",
                    modifier = Modifier
                )
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Տարբերակ $version",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Հավելվածի ID` $appId",
                        fontSize = 14.sp
                    )
                }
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
                title = "Կիսվել հավելվածով",
                icon = painterResource(R.drawable.ic_share),
                onClick = {
                    // TODO: Գործարկել Share Intent
                }
            )
        }
    }
}