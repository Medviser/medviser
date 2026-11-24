package com.arsen.medviser.ui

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsen.medviser.R
import com.arsen.medviser.models.view.AuthViewClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationContent(
    innerPadding: PaddingValues,
    authViewClient: AuthViewClient,
    onEmailVerified: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val isEnabled = !authViewClient.isSubmitting
    val pendingEmail = authViewClient.pendingVerificationEmail

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var workplace by remember { mutableStateOf("") }
    var registryNumber by remember { mutableStateOf("") }
    var selectedSpecialty by remember { mutableStateOf("Ընտանեկան բժշկություն") }
    var selectedStatus by remember { mutableStateOf("Բժիշկ") }
    var termsAccepted by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val specialties = listOf("Ընտանեկան բժշկություն")
    var expandedSpecialty by remember { mutableStateOf(false) }

    val statuses = listOf("Բժիշկ", "Միջին բուժաշխատող", "Օրդինատոր", "Ուսանող")
    var expandedStatus by remember { mutableStateOf(false) }

    LaunchedEffect(pendingEmail) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                top = 16.dp,
                bottom = innerPadding.calculateBottomPadding(),
                start = 16.dp,
                end = 16.dp
            )
            .consumeWindowInsets(innerPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (pendingEmail == null) {
            Text(
                text = "Ստեղծեք հաշիվ Medviser համակարգում",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Անուն *") },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Ազգանուն *") },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Էլ. փոստ *") },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = expandedSpecialty,
                onExpandedChange = { if (isEnabled) expandedSpecialty = it }
            ) {
                OutlinedTextField(
                    value = selectedSpecialty,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    enabled = isEnabled,
                    label = { Text("Մասնագիտություն") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSpecialty)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = isEnabled
                        ),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expandedSpecialty,
                    onDismissRequest = { expandedSpecialty = false }
                ) {
                    specialties.forEach { specialty ->
                        DropdownMenuItem(
                            text = { Text(specialty) },
                            onClick = {
                                selectedSpecialty = specialty
                                expandedSpecialty = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = expandedStatus,
                onExpandedChange = { if (isEnabled) expandedStatus = it }
            ) {
                OutlinedTextField(
                    value = selectedStatus,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    enabled = isEnabled,
                    label = { Text("Մասնագիտական կարգավիճակ") },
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
                            enabled = isEnabled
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
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = registryNumber,
                onValueChange = { registryNumber = it },
                label = { Text("Բուժաշխատողների ռեգիստրի համար") },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Գաղտնաբառ *") },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (isPasswordVisible) painterResource(R.drawable.ic_visibility_off) else painterResource(R.drawable.ic_visibility)
                    val description = if (isPasswordVisible) "Թաքցնել գաղտնաբառը" else "Ցուցադրել գաղտնաբառը"
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }, enabled = isEnabled) {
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
                        enabled = isEnabled,
                        role = Role.Checkbox,
                        onValueChange = { termsAccepted = it }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = null,
                    enabled = isEnabled
                )
                Text(
                    text = "Համաձայն եմ օգտագործման պայմաններին և անձնական տվյալների մշակմանը",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    authViewClient.register(
                        firstName = firstName,
                        lastName = lastName,
                        email = email,
                        password = password,
                        specialty = selectedSpecialty,
                        professionalStatus = selectedStatus,
                        workplace = workplace,
                        registryNumber = registryNumber,
                        acceptedTerms = termsAccepted
                    )
                },
                enabled = isEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = if (authViewClient.isSubmitting) "Գրանցվում է…" else "Գրանցվել",
                    fontSize = 16.sp
                )
            }

            TextButton(
                onClick = { authViewClient.openVerification(email) },
                enabled = isEnabled && email.isNotBlank()
            ) {
                Text("Արդեն գրանցվել եմ, ուղարկել հաստատման հղումը")
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Հաստատեք ձեր էլ․ փոստը",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Հաստատման հղումն ուղարկվել է $pendingEmail հասցեին։ Բացեք նամակը, սեղմեք հղմանը, ապա վերադարձեք և մուտք գործեք։",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = { authViewClient.resendVerificationLink() },
                enabled = isEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (authViewClient.isSubmitting) "Ուղարկվում է…" else "Նորից ուղարկել հղումը"
                )
            }

            Button(
                onClick = {
                    authViewClient.clearVerification()
                    onEmailVerified()
                },
                enabled = isEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Անցնել մուտքի էջ", fontSize = 16.sp)
            }

            TextButton(
                onClick = { authViewClient.clearVerification() },
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Փոխել տվյալները / Վերադառնալ գրանցման ձևին")
            }
        }

        authViewClient.errorMessage?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        authViewClient.infoMessage?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    Spacer(modifier = Modifier.height(80.dp))
}