package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.DashboardCardSmall
import com.arsen.medviser.components.QuestionStats
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.components.stats.ActivityCalendarCard
import com.arsen.medviser.components.stats.TopicStatCard
import com.arsen.medviser.models.view.AuthViewClient

fun readinessIndex(
    answeredQuestionCount: Int,
    totalQuestionCount: Int,
    answersNewestFirst: List<Boolean>,
): Float {
    if (totalQuestionCount <= 0 || answersNewestFirst.isEmpty()) return 0f

    val recentAnswers = answersNewestFirst.take(100)
    val recentAccuracy = recentAnswers.count { it }.toFloat() / recentAnswers.size
    val coverage = answeredQuestionCount.toFloat() / totalQuestionCount

    return coverage * recentAccuracy
}

@Composable
fun StatsScreen(navController: NavController, authViewClient: AuthViewClient){
    val scrollState = rememberScrollState()
    val activityLevels = listOf(
        0, 1, 3, 2, 0, 4, 1,
        2, 2, 0, 1, 3, 4, 2,
        1, 0, 0, 2, 3, 1, 4,
        3, 2, 4, 1, 2, 3, 4
    )
    val recentAnswers = List(100) { index -> index < 90 }
    Scaffold(
        topBar = {
            ScreenHeader(title = "Վիճակագրություն", navController = navController, authViewClient = authViewClient)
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
            QuestionStats(
                correct = 155,
                wrong = 20,
                total = 200,
                additionalText = "Գրեթե պատրաստ եք",
                readiness = readinessIndex(
                    answeredQuestionCount = 170,
                    totalQuestionCount = 324,
                    answersNewestFirst = recentAnswers,
                ),
            )
            TopicStatCard(
                modifier = Modifier.fillMaxWidth(),
                label = "Ամենաուժեղ թեմա",
                topicName = "Ռևմատոլոգիա",
                accuracy = "92% ճշգրտություն",
                isStrong = true
            )
            TopicStatCard(
                modifier = Modifier.fillMaxWidth(),
                label = "Ամենաթույլ թեմա",
                topicName = "Սրտաբանություն",
                accuracy = "45% ճշգրտություն",
                isStrong = false
            )
            ActivityCalendarCard(activityLevels = activityLevels)
            DashboardCardSmall(
                title="Սխալ պատասխանները",
                icon = painterResource(R.drawable.ic_x_circle),
                onClick = {navController.navigate(Screen.WrongAnswersScreen.route)}
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Էֆեկտիվ կրկնություն",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Դուք ունեք 22 սխալ պատասխանած հարց։ Կրկնեք դրանք՝ գիտելիքները ամրապնդելու համար։",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Button(
                        onClick = {
                            // TODO: Նավիգացիա դեպի սխալված հարցերի կրկնության էկրան
                        },
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Սկսել կրկնությունը")
                    }
                }
            }
        }
    }
}