package com.arsen.medviser.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.components.ScreenHeader

@Composable
fun RegistrationScreen(navController: NavController) {
    val scrollState = rememberScrollState()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phoneOrEmail by remember { mutableStateOf("") }
    var workplace by remember { mutableStateOf("") }
    var registryNumber by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Բժիշկ") }
    var termsAccepted by remember { mutableStateOf(false) }
    var password by remember {mutableStateOf("")}
    var isPasswordVisible by remember { mutableStateOf(false) }

    val statuses = listOf("Բժիշկ", "Միջին բուժաշխատող", "Օրդինատոր", "Ուսանող")
    var expandedStatus by remember { mutableStateOf(false) }

    val canRegister = firstName.isNotBlank() &&
            lastName.isNotBlank() &&
            phoneOrEmail.isNotBlank() &&
            selectedStatus != null &&
            termsAccepted

    Scaffold(
        topBar = {
            ScreenHeader(title = "Գրանցում", navController = navController, isAuth = true)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 16.dp,
                    end = 16.dp
                )
                .consumeWindowInsets(innerPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ստեղծեք հաշիվ Medviser համակարգում",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Անուն *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Ազգանուն *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = phoneOrEmail,
                onValueChange = { phoneOrEmail = it },
                label = { Text("Հեռախոսահամար կամ Էլ. փոստ *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = expandedStatus,
                onExpandedChange = { expandedStatus = it }
            ) {
                OutlinedTextField(
                    value = selectedStatus.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Մասնագիտական կարգավիճակ *") },
                    placeholder = { Text("Ընտրեք կարգավիճակը") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expandedStatus
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        ),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expandedStatus,
                    onDismissRequest = { expandedStatus = false }
                ) {
                    statuses.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                selectedStatus = status
                                expandedStatus = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = workplace,
                onValueChange = { workplace = it },
                label = { Text("Աշխատավայր (կլինիկա / համալսարան)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = registryNumber,
                onValueChange = { registryNumber = it },
                label = { Text("Բուժաշխատողների ռեգիստրի համար") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Գաղտնաբառ *") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (isPasswordVisible) painterResource(R.drawable.ic_visibility_off) else painterResource(R.drawable.ic_visibility)
                    val description = if (isPasswordVisible) "Թաքցնել գաղտնաբառը" else "Ցուցադրել գաղտնաբառը"
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(painter = icon, contentDescription = description)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = termsAccepted,
                        role = Role.Checkbox,
                        onValueChange = { termsAccepted = it }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = null
                )
                Text(
                    text = "Համաձայն եմ օգտագործման պայմաններին և անձնական տվյալների մշակմանը",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    // TODO: Գրանցման լոգիկա (API / SMS code)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = canRegister
            ) {
                Text(text = "Գրանցվել", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}