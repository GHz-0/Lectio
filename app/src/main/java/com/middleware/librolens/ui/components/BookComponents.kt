package com.middleware.librolens.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.middleware.librolens.data.Book
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.CoverPlaceholder
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary

/** Portada con Coil. Si no hay imagen o falla la carga, muestra un bloque de color neutro. */
@Composable
fun CoverImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(2.dp)
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
        placeholder = ColorPainter(CoverPlaceholder),
        error = ColorPainter(CoverPlaceholder),
        fallback = ColorPainter(CoverPlaceholder),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun ProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(AppShapes.Pill)
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color)
        )
    }
}

/** Tira de libro (pantalla Buscar): portada, título, autor, año y botón de guardar. */
@Composable
fun BookStrip(
    book: Book,
    isSaved: Boolean,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Strip,
        glow = book.accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverImage(
                url = book.coverUrl,
                contentDescription = "Portada de ${book.title}",
                modifier = Modifier
                    .width(76.dp)
                    .aspectRatio(2f / 3f)
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = book.title,
                    color = TextPrimary,
                    fontSize = 19.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    color = TextSecondary,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                PastelTag(book.year.toString(), book.accent)
            }
            Spacer(Modifier.width(8.dp))
            GlassIconButton(
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = if (isSaved) "Quitar de la biblioteca" else "Guardar en la biblioteca",
                onClick = onSaveClick,
                tint = if (isSaved) Mint else TextPrimary
            )
        }
    }
}

/** Tarjeta de la cuadrícula de Biblioteca: portada, título, autor y barra de progreso. */
@Composable
fun LibraryCard(book: Book, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.Strip,
        tint = book.accent,
        glow = book.accent,
        borderAlpha = 0.45f,
        onClick = onClick
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                CoverImage(
                    url = book.coverUrl,
                    contentDescription = "Portada de ${book.title}",
                    modifier = Modifier
                        .width(52.dp)
                        .aspectRatio(2f / 3f)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = book.title,
                    modifier = Modifier.weight(1f),
                    color = TextPrimary,
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = book.author,
                color = TextSecondary,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressBar(
                    progress = book.progress,
                    color = book.accent,
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${(book.progress * 100).toInt()}%",
                    color = book.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
