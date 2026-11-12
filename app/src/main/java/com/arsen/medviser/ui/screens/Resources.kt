package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.components.ResourceCard
import com.arsen.medviser.components.ScreenHeaderWithSearch

@Composable
fun ResourcesScreen(navController: NavController){
    val scrollState = rememberScrollState()
    var searchQuery by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            ScreenHeaderWithSearch(
                title = "Ռեսուրսներ",
                navController = navController,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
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

            // Օրինակելի ռեսուրսների ցանկ
            val resourcesList = listOf(
                "Հոդատապի (Gout) ուղեցույց" to "Մանրամասն տեղեկատվություն հոդատապի պատճառների, ախտանիշների և բուժման ժամանակակից մոտեցումների մասին:",
                "Ռևմատոլոգիայի հիմունքներ" to "Առանցքային գիտելիքներ հոդային հիվանդությունների և ախտորոշման մեթոդների վերաբերյալ:",
                "Կլինիկական անալիզների նորմաներ" to "Արյան ընդհանուր քննության և միզաթթվի մակարդակի ցուցանիշների ուղեցույց:",
                "Հաճախ տրվող հարցեր բժշկությունից" to "Կարևորագույն թեստային հարցերի վերլուծություններ և բացատրություններ:"
            )

            // Ֆիլտրացիա ըստ որոնման (եթե օգտատերը ինչ-որ բան է գրում)
            val filteredResources = resourcesList.filter {
                it.first.contains(searchQuery, ignoreCase = true) ||
                        it.second.contains(searchQuery, ignoreCase = true)
            }

            filteredResources.forEach { (title, description) ->
                ResourceCard(
                    title = title,
                    description = description,
                    buttonText = "Կարդալ",
                    onButtonClick = {
                        // TODO: Բացել կոնկրետ ռեսուրսը կամ հղումը
                    }
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}