package com.example.focusquest.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusquest.ui.viewmodels.SettingsViewModel

@Composable
fun SettingsScreen(
    userId:           String,
    currentName:      String,
    currentHobby:     String,
    currentGrade:     Int,
    onBack:           () -> Unit,
    onPickHobby:      () -> Unit,
    onLogout:         () -> Unit,
    onAccountDeleted: () -> Unit,
    onProfileSaved:   (name: String, grade: Int) -> Unit
) {
    val viewModel: SettingsViewModel = viewModel()

    var name             by remember { mutableStateOf(currentName) }
    var grade            by remember { mutableStateOf(if (currentGrade > 0) currentGrade.toString() else "") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var saveSuccess      by remember { mutableStateOf(false) }
    var deletePassword   by remember { mutableStateOf("") }
    var deleteError      by remember { mutableStateOf("") }
    var deleteLoading    by remember { mutableStateOf(false) }

    // Sync fields when parent data loads in (e.g. after Firestore fetch)
    LaunchedEffect(currentName) {
        if (currentName.isNotBlank() && name.isBlank()) {
            name = currentName
        }
    }
    LaunchedEffect(currentGrade) {
        if (currentGrade > 0 && grade.isBlank()) {
            grade = currentGrade.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        // ── Edit Profile ──────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Edit Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; saveSuccess = false },
                    label         = { Text("Hero Name") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value           = grade,
                    onValueChange   = { grade = it; saveSuccess = false },
                    label           = { Text("Grade (1–12)") },
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hobby: $currentHobby", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = onPickHobby) { Text("Change") }
                }

                Spacer(Modifier.height(12.dp))

                if (saveSuccess) {
                    Text("✅ Profile saved!", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        val gradeInt = grade.toIntOrNull() ?: return@Button
                        viewModel.updateProfile(userId, name.trim(), currentHobby, gradeInt)
                        onProfileSaved(name.trim(), gradeInt)
                        saveSuccess = true
                    },
                    // Allow saving as long as the field has content —
                    // either what the user typed or what came from the DB
                    enabled  = (name.isNotBlank() || currentName.isNotBlank()) &&
                            grade.toIntOrNull() in 1..12,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Changes")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Log Out ───────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Sign out of your account. Your progress will be saved.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick  = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Log Out") }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Delete Account ────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(16.dp),
            colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Danger Zone",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Permanently delete your account, profile, and all game history. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick  = {
                        deletePassword   = ""
                        deleteError      = ""
                        showDeleteDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete Account") }
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }

    // ── Logout dialog ─────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title            = { Text("Log Out?") },
            text             = { Text("You'll need to log back in to access your account.") },
            confirmButton    = {
                Button(onClick = {
                    showLogoutDialog = false
                    viewModel.logout()
                    onLogout()
                }) { Text("Log Out") }
            },
            dismissButton    = {
                OutlinedButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ── Delete account dialog ─────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!deleteLoading) showDeleteDialog = false },
            title            = { Text("Confirm Delete Account") },
            text             = {
                Column {
                    Text("Enter your password to permanently delete your account. This cannot be undone.")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value                = deletePassword,
                        onValueChange        = { deletePassword = it; deleteError = "" },
                        label                = { Text("Password") },
                        singleLine           = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier             = Modifier.fillMaxWidth(),
                        isError              = deleteError.isNotEmpty()
                    )
                    if (deleteError.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            deleteError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (deletePassword.isBlank()) {
                            deleteError = "Please enter your password."
                            return@Button
                        }
                        deleteLoading = true
                        viewModel.deleteAccount(
                            userId   = userId,
                            password = deletePassword,
                            onDone   = {
                                deleteLoading    = false
                                showDeleteDialog = false
                                onAccountDeleted()
                            },
                            onError  = { msg ->
                                deleteLoading = false
                                deleteError   = msg
                            }
                        )
                    },
                    enabled = !deleteLoading,
                    colors  = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    if (deleteLoading) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color       = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick  = { if (!deleteLoading) showDeleteDialog = false },
                    enabled  = !deleteLoading
                ) { Text("Cancel") }
            }
        )
    }
}