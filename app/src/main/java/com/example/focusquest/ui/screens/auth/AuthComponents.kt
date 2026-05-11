package com.example.focusquest.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val Navy900   = Color(0xFF0B1120)
internal val Navy800   = Color(0xFF121C30)
internal val CardBg    = Color(0xFF162035)
internal val StrokeCol = Color(0xFF2A3F60)
internal val Gold400   = Color(0xFFFBBF24)
internal val Gold300   = Color(0xFFFCD34D)
internal val TextMuted = Color(0xFF7B93B8)

@Composable
fun AuthFieldLabel(label: String, icon: String) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(icon, fontSize = 16.sp)
        Text(
            label.uppercase(),
            color         = TextMuted,
            fontSize      = 11.sp,
            fontWeight    = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = Gold400,
    unfocusedBorderColor    = StrokeCol,
    focusedContainerColor   = Navy800,
    unfocusedContainerColor = Navy800,
    focusedTextColor        = Color.White,
    unfocusedTextColor      = Color.White,
    cursorColor             = Gold400
)