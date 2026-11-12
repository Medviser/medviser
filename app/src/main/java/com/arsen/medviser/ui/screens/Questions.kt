package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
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
import com.arsen.medviser.components.AnswerCard
import com.arsen.medviser.components.AnswerStatus
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.ScreenHeader
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionsScreen(navController: NavController) {
    var selectedOption by remember { mutableStateOf<String?>(null) }

    // Bottom Sheet-ի վիճակը
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var isAnswerCorrect by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 1,
            )
        },
        topBar = {
            ScreenHeader(title = "Հարցեր", navController = navController)
        },
        floatingActionButtonPosition = FabPosition.Center, // Կարևոր է ամբողջ լայնությամբ տարածելու համար
        floatingActionButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp), // Կողքերից բացատ, որպեսզի չկպնեն եզրերին
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SmallFloatingActionButton(onClick = { /*TODO: Նախորդ հարց*/ }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_prev),
                        contentDescription = "Նախորդը"
                    )
                }
                SmallFloatingActionButton(onClick = { /*TODO: Հաջորդ հարց*/ }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_next),
                        contentDescription = "Հաջորդը"
                    )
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
                        onClick = {
                            if (selectedOption != null) return@AnswerCard
                            selectedOption = letter
                            isAnswerCorrect = (letter == correctOption)
                            showBottomSheet = true
                        },
                        status = cardStatus,
                        enabled = selectedOption == null
                    )
                }
                Spacer(modifier = Modifier.height(80.dp))
            }

            if (showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false },
                    sheetState = sheetState,
                    containerColor = if (isAnswerCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = if (isAnswerCorrect) R.drawable.ic_check else R.drawable.ic_wrong),
                                contentDescription = "Answer Icon",
                                modifier = Modifier.size(20.dp),
                                tint = if (isAnswerCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isAnswerCorrect) "Ճիշտ է" else "Սխալ է",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAnswerCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        if (!isAnswerCorrect) {
                            Text(
                                text = "Ճիշտ պատասխան՝ Առաջին մետատարզոֆալանգային հոդը",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = "Հոդատապի առաջին նոպան դեպքերի մեծ մասում ախտահարում է մեծ մատի հիմքի հոդը, այսինքն՝ առաջին մետատարզոֆալանգային հոդը (պոդագրա)։ Դրան նպաստում են այդ հոդի ավելի ցածր ջերմաստիճանը և մշտական մեխանիկական ծանրաբեռնվածությունը, որոնք նպաստում են միզաթթվային բյուրեղների նստեցմանը։ Դաստակի, անկյունային և քունք-ստործնոտային հոդերը առաջին նոպայի համար բնորոշ չեն։",
                            fontSize = 12.sp,
                            color = if (isAnswerCorrect) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        showBottomSheet = false
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Հասկանալի է")
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}