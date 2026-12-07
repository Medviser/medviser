package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.components.ResourceCard
import com.arsen.medviser.components.ScreenHeaderWithSearch
import kotlinx.coroutines.CancellationException

data class ResourceUiItem(
    val id: String? = null,
    val title: String,
    val description: String,
    val url: String
)

@Composable
fun ResourcesScreen(
    navController: NavController,
    loadResources: suspend () -> List<ResourceUiItem>
) {
    val uriHandler = LocalUriHandler.current

    var searchQuery by remember { mutableStateOf("") }
    var resources by remember {
        mutableStateOf<List<ResourceUiItem>>(emptyList())
    }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null

        try {
            resources = loadResources()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.message
                ?: "Չհաջողվեց բեռնել ռեսուրսները"
        } finally {
            isLoading = false
        }
    }

    val filteredResources = remember(resources, searchQuery) {
        val query = searchQuery.trim()

        resources.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            ScreenHeaderWithSearch(
                title = "Ռեսուրսներ",
                navController = navController,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it }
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
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                resources.isEmpty() -> {
                    Text(
                        text = "Ռեսուրսներ չեն գտնվել",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                filteredResources.isEmpty() -> {
                    Text(
                        text = "Որոնման արդյունքներ չեն գտնվել",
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

                        filteredResources.forEach { item ->
                            ResourceCard(
                                title = item.title,
                                description = item.description,
                                buttonText = "Կարդալ",
                                onButtonClick = {
                                    uriHandler.openUri(item.url)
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