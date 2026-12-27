package com.example.crossychicken.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R

val Bungee = FontFamily(Font(R.font.bungee_regular))

val Typography = Typography(
    // game title
    displayMedium = TextStyle(fontFamily = Bungee, fontSize = 56.sp, lineHeight = 1.05.em),
    // menu titles
    headlineMedium = TextStyle(fontFamily = Bungee, fontSize = 32.sp, lineHeight = 38.sp),
    // main button
    titleLarge = TextStyle(fontFamily = Bungee, fontSize = 24.sp, lineHeight = 30.sp),
    // other buttons and scores
    titleMedium = TextStyle(fontFamily = Bungee, fontSize = 17.sp, lineHeight = 24.sp)
)
