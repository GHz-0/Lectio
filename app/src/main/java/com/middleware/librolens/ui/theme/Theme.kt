package com.middleware.librolens.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Radios de esquina de toda la app. Para cambiar el redondeo basta con editar estos valores.
 * Las tarjetas usan 6 dp para conservar esquinas suaves y una silueta rectangular.
 */
object AppShapes {
    val Strip = RoundedCornerShape(6.dp)
    val Card = RoundedCornerShape(6.dp)
    val Button = RoundedCornerShape(22.dp)
    val TabBar = RoundedCornerShape(30.dp)
    val Pill = RoundedCornerShape(50)
}

private val ColorsDark = darkColorScheme(
    primary = Mint,
    onPrimary = OnAccent,
    secondary = Lavender,
    tertiary = Peach,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgMid,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
)

@Composable
fun LibroLensTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorsDark, content = content)
}
