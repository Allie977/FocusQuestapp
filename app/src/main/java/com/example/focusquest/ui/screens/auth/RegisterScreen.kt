package com.example.focusquest.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusquest.ui.viewmodels.AuthState
import com.example.focusquest.ui.viewmodels.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel:     AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onGoToLogin:       () -> Unit
) {
    var email        by remember { mutableStateOf("") }
    var password     by remember { mutableStateOf("") }
    var confirmPass  by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val authState by authViewModel.authState.collectAsState()
    val isLoading  = authState is AuthState.Loading
    val errorMsg   = (authState as? AuthState.Error)?.message

    val passwordsMatch = password == confirmPass
    val isValid = email.contains("@") &&
            password.length >= 6 &&
            passwordsMatch

    val pulse = rememberInfiniteTransition(label = "pulse")
    val floatY by pulse.animateFloat(
        initialValue = 0f, targetValue = -8f, label = "float",
        animationSpec = infiniteRepeatable(
            animation  = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    val starAlpha by pulse.animateFloat(
        initialValue = 0.4f, targetValue = 1f, label = "alpha",
        animationSpec = infiniteRepeatable(
            animation  = tween(1400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    LaunchedEffect(email, password) {
        if (authState is AuthState.Error) authViewModel.resetState()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Navy800, Color(0xFF0D1829))))
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-60).dp, y = (-40).dp)
                .background(
                    Brush.radialGradient(listOf(Gold400.copy(alpha = 0.06f), Color.Transparent)),
                    shape = RoundedCornerShape(50)
                )
        )

        Text("✦", color = Gold300.copy(alpha = starAlpha), fontSize = 22.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 80.dp, end = 28.dp).offset(y = floatY.dp))
        Text("✦", color = Color(0xFF34D399).copy(alpha = starAlpha * 0.7f), fontSize = 14.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 130.dp, end = 64.dp).offset(y = (-floatY).dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 80.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(20.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Gold400, Color(0xFFF59E0B)))),
                contentAlignment = Alignment.Center
            ) { Text("🛡️", fontSize = 34.sp) }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Gold400.copy(alpha = 0.12f))
                    .border(1.dp, Gold400.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    "JOIN THE QUEST", color = Gold300, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize   = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Your adventure starts here",
                color     = TextMuted,
                fontSize  = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(24.dp),
                        ambientColor = Gold400.copy(alpha = 0.08f),
                        spotColor    = Gold400.copy(alpha = 0.12f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBg)
                    .border(1.dp, StrokeCol, RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    AuthFieldLabel("Email", "📧")
                    OutlinedTextField(
                        value           = email,
                        onValueChange   = { email = it },
                        placeholder     = { Text("Enter your email...", color = TextMuted) },
                        singleLine      = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier        = Modifier.fillMaxWidth(),
                        shape           = RoundedCornerShape(14.dp),
                        colors          = authFieldColors()
                    )

                    HorizontalDivider(color = StrokeCol)

                    AuthFieldLabel("Password", "🔒")
                    OutlinedTextField(
                        value                = password,
                        onValueChange        = { password = it },
                        placeholder          = { Text("At least 6 characters...", color = TextMuted) },
                        singleLine           = true,
                        visualTransformation = if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { showPassword = !showPassword }) {
                                Text(
                                    if (showPassword) "Hide" else "Show",
                                    color    = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = authFieldColors()
                    )

                    HorizontalDivider(color = StrokeCol)

                    AuthFieldLabel("Confirm Password", "🔒")
                    OutlinedTextField(
                        value                = confirmPass,
                        onValueChange        = { confirmPass = it },
                        placeholder          = { Text("Repeat your password...", color = TextMuted) },
                        singleLine           = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions      = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError              = confirmPass.isNotEmpty() && !passwordsMatch,
                        modifier             = Modifier.fillMaxWidth(),
                        shape                = RoundedCornerShape(14.dp),
                        colors               = authFieldColors()
                    )

                    if (confirmPass.isNotEmpty() && !passwordsMatch) {
                        Text("⚠️ Passwords do not match", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                    }

                    if (errorMsg != null) {
                        Text("⚠️ $errorMsg", color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    authViewModel.register(email, password) {
                        onRegisterSuccess()
                    }
                },
                enabled        = isValid && !isLoading,
                modifier       = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(
                        elevation    = if (isValid) 18.dp else 0.dp,
                        shape        = RoundedCornerShape(16.dp),
                        ambientColor = Gold400.copy(alpha = 0.4f),
                        spotColor    = Gold400.copy(alpha = 0.5f)
                    ),
                shape          = RoundedCornerShape(16.dp),
                colors         = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isValid && !isLoading)
                                Brush.linearGradient(listOf(Gold400, Color(0xFFF59E0B)))
                            else
                                Brush.linearGradient(listOf(StrokeCol, StrokeCol)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color       = Navy900,
                            modifier    = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Create Account  🛡️",
                            fontSize   = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = if (isValid) Navy900 else TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", color = TextMuted, fontSize = 14.sp)
                TextButton(onClick = {
                    authViewModel.resetState()
                    onGoToLogin()
                }) {
                    Text(
                        "Log In",
                        color      = Gold400,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}