package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.components.AchievementItem
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

@Composable
fun AchievementsScreen(
    navController: NavController,
    authViewClient: AuthViewClient
) {
    val scrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 3,
            )
        },
        topBar = {
            ScreenHeader(title = "Ձեռքբերումներ", navController = navController, authViewClient = authViewClient)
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
            AchievementItem(
                title = "Առաջին քայլ",
                description = "Անցել է առաջին հարցը։",
                isUnlocked = true,
                imageId = R.drawable.first_step
            )
            AchievementItem(
                title = "Անհապաղ օգնություն",
                description = "Ճիշտ պատասխանել առաջին 5 հարցին անընդմեջ։",
                isUnlocked = false,
                imageId = R.drawable.immediate_help
            )
            AchievementItem(
                title = "Անսխալ դիագնոզ",
                description = "Ավարտել 10 հարցից բաղկացած թեստը առանց որևէ սխալի (100% արդյունք)։",
                isUnlocked = false,
                imageId = R.drawable.correct_diagnose
            )
            AchievementItem(
                title = "Շտապօգնության արագություն",
                description = "10 հարցին պատասխանել շատ արագ (օրինակ՝ վայրկյանների ընթացքում):",
                isUnlocked = false,
                imageId = R.drawable.emergency_speed
            )
            AchievementItem(
                title = "Առողջ սովորություն",
                description = "Մտնել հավելված և լուծել հարցեր 3 կամ 7 օր անընդմեջ։",
                isUnlocked = false,
                imageId = R.drawable.healthy_streak
            )
            AchievementItem(
                title = "Բժշկական գիտությունների դոկտոր",
                description = "Հավաքել ընդհանուր 100 կամ 500 ճիշտ պատասխան։",
                isUnlocked = false,
                imageId = R.drawable.science_graduation
            )
            AchievementItem(
                title = "Բախտի բանալի",
                description = "Օգտագործել գլխավոր մենյուի մեջտեղի զառի կոճակը 50 անգամ։",
                isUnlocked = false,
                imageId = R.drawable.key_of_luck
            )
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}