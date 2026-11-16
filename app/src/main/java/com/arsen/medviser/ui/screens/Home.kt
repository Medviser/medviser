package com.arsen.medviser.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.CategoryCard
import com.arsen.medviser.components.DashboardCard
import com.arsen.medviser.components.DashboardCardSmall
import com.arsen.medviser.components.QuestionStats

@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 0,
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Image(
                        painter = painterResource(id = R.drawable.logomark),
                        contentDescription = "Medviser",
                        modifier = Modifier
                    )
                },
                actions = {
                    IconButton(onClick = {navController.navigate(Screen.ProfileScreen.route)}) {
                        Icon(
                            painter = painterResource(R.drawable.ic_profile),
                            contentDescription = "User profile",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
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
            QuestionStats(
                correct = 150,
                wrong = 20
            )
            DashboardCardSmall(
                title = "Այսօրվա կրկնություն՝ 12 հարց",
                icon = painterResource(R.drawable.ic_history_edu),
                onClick = {
                    // TODO: Բացել պարապմունքի ռեժիմ կրկնված հարցերով
                }
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardCard(
                        title = "Ռեսուրսներ",
                        iconRes = R.drawable.ic_books,
                        modifier = Modifier.weight(1f),
                        onClick = {navController.navigate(Screen.ResourceScreen.route)}
                    )
                    DashboardCard(
                        title = "Վիճակագրություն",
                        iconRes = R.drawable.ic_chart,
                        modifier = Modifier.weight(1f),
                        onClick = {navController.navigate(Screen.StatsScreen.route)}
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardCard(
                        title = "Ամենաբարդ հարցերը",
                        iconRes = R.drawable.ic_flame,
                        modifier = Modifier.weight(1f),
                        onClick = {navController.navigate(Screen.HardestScreen.route)}
                    )
                    DashboardCard(
                        title = "Քննության ռեժիմ",
                        iconRes = R.drawable.ic_question_answer,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            // TODO: Բացել մոդալ և ընտրել հարցերի քանակը (20 / 50 / 100)
                            navController.navigate(Screen.ExamScreen.route)
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    DashboardCard(
                        title = "Էջանիշներ",
                        iconRes = R.drawable.ic_bookmarks,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            // TODO: Բացել Էջանիշների ցանկը
                        }
                    )
                    DashboardCard(
                        title = "Պատմություն",
                        iconRes = R.drawable.ic_history,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            // TODO: Բացել պատմության ցանկը
                        }
                    )
                }
            }
            HorizontalDivider(thickness = 2.dp)
            CategoryCard(
                title = "Ընտանեկան բժշկություն",
                description = "1-324 հարցեր",
                onClick = { navController.navigate(Screen.CategoryScreen.withArgs("Ընտանեկան բժշկություն")) }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}