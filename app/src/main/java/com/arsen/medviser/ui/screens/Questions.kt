package com.arsen.medviser.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.AnswerCard
import com.arsen.medviser.components.AnswerSheet
import com.arsen.medviser.components.AnswerStatus
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.models.view.AuthViewClient

enum class QuestionFlow {
    PRACTICE,
    EXAM,
    HARD_QUESTION,
    RANDOM_QUESTION
}

@Composable
fun QuestionsScreen(navController: NavController, flow: QuestionFlow = QuestionFlow.PRACTICE, authViewClient: AuthViewClient) {
    var selectedOption by remember { mutableStateOf<String?>(null) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var isAnswerCorrect by remember { mutableStateOf(false) }

    val isRandom = flow == QuestionFlow.RANDOM_QUESTION
    val isExam = flow==QuestionFlow.EXAM
    val name = when (flow){
        QuestionFlow.PRACTICE -> "Պարապման ռեժիմ"
        QuestionFlow.EXAM -> "Քննության ռեժիմ"
        QuestionFlow.HARD_QUESTION -> "Ամենաբարդ հարցերը"
        QuestionFlow.RANDOM_QUESTION -> "Պատահական հարցեր"
    }
    val animatedProgress by animateFloatAsState(
        targetValue = 0.5f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
    )

    Scaffold(
        topBar = {
            ScreenHeader(
                title = name,
                navController = navController,
                backRoute = if (flow === QuestionFlow.PRACTICE) Screen.CategoryScreen.withArgs("Ընտանեկան բժշկություն") else Screen.HomeScreen.route,
                description = if(isExam) "Մնացել է՝ 30:00" else null,
                authViewClient = authViewClient
            )
        },
        floatingActionButtonPosition = if(isRandom) FabPosition.End else FabPosition.Center,
        floatingActionButton = {
            if(isRandom){
                SmallFloatingActionButton(onClick = { /* TODO: Նոր հարց */ }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_dice),
                        contentDescription = "Նոր հարց"
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp), // Կողքերից բացատ, որպեսզի չկպնեն եզրերին
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    SmallFloatingActionButton(onClick = { /*TODO: Նախորդ հարց*/ }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_prev),
                            contentDescription = "Նախորդը"
                        )
                    }
                    if(!isExam) {
                        SmallFloatingActionButton(onClick = { /*TODO: Նշել որպես կարևոր*/ }){
                            Icon(
                                painter = painterResource(R.drawable.ic_bookmark_add),
                                contentDescription = "Նշել որպես կարևոր"
                            )
                        }
                    }
                    SmallFloatingActionButton(onClick = { /*TODO: Հաջորդ հարց*/ }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_next),
                            contentDescription = "Հաջորդը"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding(),
                        start = 12.dp,
                        end = 12.dp
                    )
                    .consumeWindowInsets(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if(isExam) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "50%",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                        )
                        Text(
                            text = "40 / 80",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Text(
                    text = "Հոդատապի առաջին սուր նոպան առավել հաճախ ո՞ր հոդն է ախտահարում։",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val options = listOf(
                    "Ա" to "Առաջին մետատարզոֆալանգային հոդը",
                    "Բ" to "Դաստակի հոդը",
                    "Գ" to "Անկյունային հոդը",
                    "Դ" to "Քունք-ստործնոտային հոդը"
                )

                // Ճիշտ պատասխանն է "Ա"
                val correctOption = "Ա"

                options.forEach { (letter, text) ->
                    val cardStatus = when {
                        selectedOption == null -> AnswerStatus.NO_ANSWER
                        letter == correctOption -> AnswerStatus.CORRECT // Ճիշտ պատասխանը միշտ ցույց է տալիս ✓
                        selectedOption == letter -> AnswerStatus.WRONG  // Եթե օգտատերը սխալ է ընտրել սա -> ✕
                        else -> AnswerStatus.NO_ANSWER
                    }
                    AnswerCard(
                        optionLetter = letter,
                        text = text,
                        isSelected = selectedOption == letter,
                        status = cardStatus,
                        enabled = isExam || selectedOption == null,
                        isExam = isExam,
                        onClick = {
                            if (isExam || selectedOption == null) {
                                selectedOption = letter
                                if (!isExam) {
                                    isAnswerCorrect = letter == correctOption
                                    showBottomSheet = true
                                }
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (showBottomSheet) {
                AnswerSheet(
                    isCorrect = isAnswerCorrect,
                    onDismissRequest = { showBottomSheet = false },
                    onClickContinue = { showBottomSheet = false }
                )
            }
        }
    }
}