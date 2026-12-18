package com.arsen.medviser.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.*
import com.arsen.medviser.models.view.AuthViewClient

private enum class SubscriptionPlan(
    val id: String,
    val title: String,
    val priceText: String,
    val subtitle: String,
    val badge: String? = null
) {
    MONTHLY("monthly", "Ամսական", "1 900 ֏ / ամիս", "Առանց երկարաժամկետ պարտավորության"),
    YEARLY("yearly", "Տարեկան", "16 900 ֏ / տարի", "Խնայում ես մոտ 25%", badge = "Առաջարկվող")
}

@Composable
fun SubscriptionScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()
    var selectedPlan by remember { mutableStateOf(SubscriptionPlan.YEARLY) }
    var isActiveSubscription by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 3,
            )
        },
        topBar = {
            ScreenHeader(
                title = "Բաժանորդագրություն",
                navController = navController,
                authViewClient = authViewClient,
                backRoute = Screen.SettingsScreen.route
            )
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

            // Ընթացիկ կարգավիճակ
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isActiveSubscription) "Ակտիվ բաժանորդագրություն" else "Անվճար տարբերակ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isActiveSubscription)
                            "Դու ունես հասանելիություն բոլոր հարցերին, էջանիշներին և սինքրոնիզացիային։"
                        else
                            "Բացիր բոլոր պրակտիկ իրավիճակները և ամպային սինքրոնիզացիան։",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Պլանների ընտրություն
            SubscriptionPlan.entries.forEach { plan ->
                val isSelected = selectedPlan == plan
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedPlan = plan
                            statusMessage = null
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = plan.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                plan.badge?.let { badgeText ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = badgeText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = plan.subtitle,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = plan.priceText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedPlan = plan
                                    statusMessage = null
                                }
                            )
                        }
                    }
                }
            }

            // Ինչ է ներառում
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ի՞նչ է ներառում",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("• Ամբողջական հարցաշար և կլինիկական իրավիճակներ", fontSize = 14.sp)
                    Text("• Անսահմանափակ էջանիշներ և սինքրոնիզացիա", fontSize = 14.sp)
                    Text("• Առաջնահերթ թարմացումներ", fontSize = 14.sp)
                }
            }

            statusMessage?.let { msg ->
                Text(
                    text = msg,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Գործողության կոճակներ
            Button(
                onClick = {
                    // TODO: Միացնել Google Play Billing / backend հաստատմանը
                    isActiveSubscription = true
                    statusMessage = "Ընտրված է «${selectedPlan.title}» պլանը։"
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (isActiveSubscription) "Փոխել պլանը" else "Շարունակել",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = {
                    // TODO: Restore purchases
                    statusMessage = "Գնումների վերականգնման ստուգումը պատրաստ է միացման։"
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(text = "Վերականգնել գնումը")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}