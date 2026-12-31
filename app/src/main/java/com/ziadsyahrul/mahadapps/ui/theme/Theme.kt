package com.ziadsyahrul.mahadapps.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.ziadsyahrul.mahadapps.R

val Navy = Color(0xFF14213D)
val NightNavy = Color(0xFF17173D)
val Teal = Color(0xFF018786)

private val Playfair = FontFamily(Font(R.font.playfair_display))

private val Colors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Color.White,
    background = Color(0xFFFAFAFA),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black
)

private val Type = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontFamily = Playfair),
        headlineSmall = headlineSmall.copy(fontFamily = Playfair),
        titleLarge = titleLarge.copy(fontFamily = Playfair),
        titleMedium = titleMedium.copy(fontFamily = Playfair)
    )
}

/** Teks Arab: rata kanan, ditulis dari kanan ke kiri, dengan jarak baris longgar untuk harakat. */
val ArabicTextStyle = TextStyle(
    fontSize = 25.sp,
    lineHeight = 48.sp,
    textAlign = TextAlign.Right,
    textDirection = TextDirection.Rtl
)

@Composable
fun MahadTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
