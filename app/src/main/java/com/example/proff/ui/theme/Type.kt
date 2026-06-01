package com.example.proff.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.proff.R

val JostFontFamily = FontFamily(
    Font(R.font.jost_regular, FontWeight.Normal),
    Font(R.font.jost_medium, FontWeight.Medium),
    Font(R.font.jost_semibold, FontWeight.SemiBold),
    Font(R.font.jost_bold, FontWeight.Bold)
)

val Typography = Typography(
    titleLarge = TextStyle(
        fontFamily = JostFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        color = ProffText
    ),
    bodyLarge = TextStyle(
        fontFamily = JostFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = ProffText
    ),
    titleMedium = TextStyle(
        fontFamily = JostFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        color = ProffText
    ),
    bodyMedium = TextStyle(
        fontFamily = JostFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = ProffText
    )
)