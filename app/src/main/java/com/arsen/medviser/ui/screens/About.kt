package com.arsen.medviser.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import com.arsen.medviser.components.*
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun AboutScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val version = BuildConfig.VERSION_NAME
    val versionCode = BuildConfig.VERSION_CODE

    val githubUrl = "https://github.com/Medviser/medviser"
    val releasesUrl = "$githubUrl/releases"

    val nihUrl = "https://nih.am/am/subdivisions/certificate_national_center_senior_tests"

    val supportEmail = "YOUR_SUPPORT_EMAIL"

    fun openUrl(url: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, url.toUri())
            )
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "Հղումը բացելու հավելված չի գտնվել",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun sendFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:$supportEmail".toUri()

            putExtra(
                Intent.EXTRA_SUBJECT,
                "Medviser — Հետադարձ կապ"
            )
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

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Հավելվածի մասին",
                navController = navController,
                authViewClient = authViewClient
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .consumeWindowInsets(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Հավելվածի լոգոն և տարբերակը
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Logomark()

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "v$version",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )

                    Text(
                        text = "Build $versionCode",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(thickness = 2.dp)

            AboutSectionTitle("Հավելվածի մասին")

            Text(
                text = "Medviser-ը ՀՀ բուժաշխատողների համար " +
                        "նախատեսված կրթական հավելված է։ " +
                        "Դրա հիմնական նպատակն է աջակցել " +
                        "մասնագիտական գործունեության " +
                        "հավաստագրման քննություններին պատրաստվելուն։",
                fontSize = 14.sp
            )

            AboutSectionTitle("Հիմնական հնարավորությունները")

            listOf(
                "Թեստային հարցաշարեր ըստ մասնագիտությունների",
                "Պարապման ռեժիմ",
                "Քննության ռեժիմ",
                "Պատահական և բարդ հարցեր",
                "Պատասխանների բացատրություններ",
                "Անձնական վիճակագրություն",
                "Էջանիշների պահպանում",
                "Մասնագիտական ռեսուրսներ",
                "Հարցերի վերաբերյալ զեկույցների ուղարկում"
            ).forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = feature,
                        fontSize = 14.sp
                    )
                }
            }

            HorizontalDivider(thickness = 2.dp)

            AboutSectionTitle("Տեղեկատվության աղբյուրներ")

            Text(
                text = "Հարցաշարերի հիմնական աղբյուրը " +
                        "Առողջապահության ազգային ինստիտուտի " +
                        "Մասնագիտական գործունեության հավաստագրման " +
                        "ազգային կենտրոնի հրապարակած նյութերն են։",
                fontSize = 14.sp
            )

            SettingsItem(
                title = "ԱԱԻ-ի պաշտոնական հարցաշարեր",
                icon = painterResource(R.drawable.ic_books),
                onClick = {
                    openUrl(nihUrl)
                }
            )

            HorizontalDivider(thickness = 2.dp)

            AboutSectionTitle("Նախագիծ և թարմացումներ")

            SettingsItem(
                title = "GitHub Repository",
                icon = painterResource(R.drawable.ic_github),
                onClick = {
                    openUrl(githubUrl)
                }
            )

            SettingsItem(
                title = "Թարմացումներ և տարբերակներ",
                icon = painterResource(R.drawable.ic_history),
                onClick = {
                    openUrl(releasesUrl)
                }
            )

            SettingsItem(
                title = "Կապ մեզ հետ",
                icon = painterResource(R.drawable.ic_feedback),
                onClick = {
                    sendFeedback()
                }
            )

            HorizontalDivider(thickness = 2.dp)

            AboutSectionTitle("Կարևոր տեղեկություն")

            Text(
                text = "Medviser-ը նախատեսված է կրթական " +
                        "նպատակների համար։ Այն չի փոխարինում " +
                        "մասնագիտական բժշկական ուղեցույցներին " +
                        "կամ կլինիկական որոշումներին։",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Text(
                text = "© 2026 Medviser",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AboutSectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.primary
    )
}