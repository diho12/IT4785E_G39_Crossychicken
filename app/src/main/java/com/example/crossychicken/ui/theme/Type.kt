package com.example.crossychicken.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R

/** Every letter is as wide as the font size, so sizes are smaller than usual. */
val PressStart = FontFamily(Font(R.font.press_start_2p))

val Typography = Typography(
    // game title
    displayMedium = TextStyle(fontFamily = PressStart, fontSize = 44.sp, lineHeight = 1.1.em),
    // menu titles
    headlineMedium = TextStyle(fontFamily = PressStart, fontSize = 26.sp, lineHeight = 34.sp),
    // main button
    titleLarge = TextStyle(fontFamily = PressStart, fontSize = 20.sp, lineHeight = 28.sp),
    // other buttons and scores
    titleMedium = TextStyle(fontFamily = PressStart, fontSize = 14.sp, lineHeight = 20.sp),
    // names on cards
    labelLarge = TextStyle(fontFamily = PressStart, fontSize = 12.sp, lineHeight = 18.sp)
)
