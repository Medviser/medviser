package com.arsen.medviser.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsen.medviser.R
import com.arsen.medviser.components.DashboardCard

@Composable
fun HomeScreen(modifier: Modifier = Modifier, innerPadding: PaddingValues) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = 12.dp,
                top = 30.dp,
                end = 12.dp,
                bottom = 15.dp
            )
            .consumeWindowInsets(innerPadding)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Վերնագիր և Պրոֆիլ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logomark),
                    contentDescription = "A description of the image for accessibility",
                    modifier = modifier
                )
            }

            // Օգտատիրոջ կլոր նկար/իկոնա
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_profile), // Ժամանակավոր իկոնա, կարող եք փոխել պրոֆիլի իկոնայով
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 2. Առקדխման / Առաջընթացի քարտ (Progress Card)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "50%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                // Progress Bar
                LinearProgressIndicator(
                    progress = { 0.5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Սխալներ: 22/1024",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Ճիշտ: 155/1024",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3. 2x2 Ցանց (Grid) հիմնական բաժինների համար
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
                    onClick = {}
                )
                DashboardCard(
                    title = "Վերլուծություն",
                    iconRes = R.drawable.ic_chart,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardCard(
                    title = "Ամենաբարդերը",
                    iconRes = R.drawable.ic_flame,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
                DashboardCard(
                    title = "Որոնել հարցեր",
                    iconRes = R.drawable.ic_search,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }
        }
    }
}