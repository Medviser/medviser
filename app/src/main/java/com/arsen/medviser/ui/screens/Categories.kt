package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.CategoryCard
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

data class SpecialtyUiItem (
    val id: String? = null,
    val name: String,
    val slug: String,
    val questions: Int = 0
)

@Composable
fun CategoriesScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    loadSpecialties: suspend () -> List<SpecialtyUiItem>
) {
    var specialties by remember { mutableStateOf<List<SpecialtyUiItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            specialties = loadSpecialties()
        } catch (e: Exception) {
            errorMessage = e.message ?: "Չհաջողվեց բեռնել մասնագիտությունները"
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 1,
            )
        },
        topBar = {
            ScreenHeader(
                title = "Մասնագիտություններ",
                navController = navController,
                authViewClient = authViewClient
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 12.dp,
                    end = 12.dp
                )
                .consumeWindowInsets(innerPadding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                specialties.isEmpty() -> {
                    Text(
                        text = "Մասնագիտություններ չեն գտնվել",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))
                        specialties.forEach { item ->
                            CategoryCard(
                                title = item.name,
                                description = "${item.questions} հարցեր",
                                onClick = {
                                    navController.navigate(Screen.CategoryScreen.withArgs(item.slug))
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}