package com.middleware.librolens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.middleware.librolens.ui.theme.AppShapes

/**
 * Efecto "liquid glass" sin desenfoque (blur), para que sea ligero:
 *  1. Relleno blanco translúcido con degradado vertical (más brillo arriba).
 *  2. Luz de color (glow) opcional que entra por el lado izquierdo.
 *  3. Borde de 1 dp con degradado: brillo en la esquina superior izquierda y tinte en la inferior derecha.
 */
fun Modifier.glass(
    shape: Shape = AppShapes.Card,
    tint: Color = Color.White,
    fillAlpha: Float = 0.08f,
    borderAlpha: Float = 0.32f,
    glow: Color? = null,
    base: Color = Color.Transparent,
): Modifier {
    val rim = glow ?: tint
    return this
        .clip(shape)
        .background(base)
        .background(
            Brush.verticalGradient(
                listOf(
                    tint.copy(alpha = fillAlpha + 0.05f),
                    tint.copy(alpha = fillAlpha * 0.6f)
                )
            )
        )
        .glowInside(glow)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = borderAlpha),
                    Color.White.copy(alpha = 0.04f),
                    rim.copy(alpha = borderAlpha * 0.7f)
                )
            ),
            shape = shape
        )
}

private fun Modifier.glowInside(color: Color?): Modifier =
    if (color == null) this else this.drawWithCache {
        val brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.26f), Color.Transparent),
            center = Offset(0f, size.height * 0.5f),
            radius = size.height * 1.2f
        )
        onDrawBehind { drawRect(brush) }
    }

/** Contenedor de cristal. Si se pasa [onClick], el efecto de toque queda recortado a la forma. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = AppShapes.Card,
    tint: Color = Color.White,
    glow: Color? = null,
    fillAlpha: Float = 0.08f,
    borderAlpha: Float = 0.32f,
    base: Color = Color.Transparent,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .glass(shape, tint, fillAlpha, borderAlpha, glow, base)
            .then(clickModifier),
        content = content
    )
}
