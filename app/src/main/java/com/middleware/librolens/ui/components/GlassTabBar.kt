package com.middleware.librolens.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.BgDeep
import com.middleware.librolens.ui.theme.TextSecondary

data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

/**
 * Barra inferior flotante en forma de píldora, con icono y etiqueta.
 * El destino activo toma su color de acento y un halo suave. Sin blur: el fondo es casi opaco
 * para que el contenido que pasa por detrás no estorbe.
 */
@Composable
fun GlassTabBar(
    items: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(68.dp)
            .glass(
                shape = AppShapes.TabBar,
                fillAlpha = 0.07f,
                borderAlpha = 0.38f,
                base = BgDeep.copy(alpha = 0.82f)
            )
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            TabButton(
                item = item,
                selected = index == selectedIndex,
                modifier = Modifier.weight(1f)
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelect(index)
            }
        }
    }
}

@Composable
private fun TabButton(
    item: TabItem,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val color by animateColorAsState(if (selected) item.accent else TextSecondary, label = "tabColor")
    val glowAlpha by animateFloatAsState(if (selected) 0.30f else 0f, label = "tabGlow")
    Column(
        modifier = modifier
            .fillMaxHeight()
            .drawBehind {
                if (glowAlpha > 0f) {
                    val r = size.minDimension * 0.62f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(item.accent.copy(alpha = glowAlpha), Color.Transparent),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(item.icon, contentDescription = item.label, tint = color, modifier = Modifier.size(26.dp))
        Text(
            text = item.label,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
