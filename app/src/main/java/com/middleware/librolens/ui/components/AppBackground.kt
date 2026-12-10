package com.middleware.librolens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.middleware.librolens.ui.theme.BgDeep
import com.middleware.librolens.ui.theme.BgMid
import com.middleware.librolens.ui.theme.Teal
import com.middleware.librolens.ui.theme.Violet

/**
 * Fondo estático: degradado vertical y dos manchas de luz suaves (violeta y turquesa).
 * Los pinceles se crean una sola vez por tamaño y no usan desenfoque, por lo que el costo es mínimo.
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgMid, BgDeep)))
            .drawWithCache {
                val violet = Brush.radialGradient(
                    colors = listOf(Violet.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.12f),
                    radius = size.width * 0.9f
                )
                val teal = Brush.radialGradient(
                    colors = listOf(Teal.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.78f),
                    radius = size.width
                )
                onDrawBehind {
                    drawRect(violet)
                    drawRect(teal)
                }
            },
        content = content
    )
}
