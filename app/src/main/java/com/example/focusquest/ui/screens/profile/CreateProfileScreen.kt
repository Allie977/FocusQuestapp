package com.example.focusquest.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusquest.ui.viewmodels.ProfileViewModel

@Composable
fun CreateProfileScreen(
    userId: String,                              // ← real Firebase UID
    onProfileCreated: (name: String, hobby: String) -> Unit
) {
    val viewModel: ProfileViewModel = viewModel()

    var name  by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }

    val gradeInt = grade.toIntOrNull() ?: 0
    val isValid  = name.isNotBlank() && gradeInt in 1..12

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Create Your Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Tell us about yourself, hero!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    label         = { Text("Hero Name") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = grade,
                    onValueChange = { grade = it },
                    label         = { Text("Grade (1–12)") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                // Save with real Firebase UID, default hobby; hobby is picked next screen
                viewModel.createProfile(
                    userId = userId,
                    name   = name.trim(),
                    hobby  = "Soccer",     // placeholder — overwritten after PickHobby
                    grade  = gradeInt
                )
                onProfileCreated(name.trim(), "Soccer")
            },
            enabled  = isValid,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Text("Begin Quest", fontWeight = FontWeight.Bold)
        }
    }
}