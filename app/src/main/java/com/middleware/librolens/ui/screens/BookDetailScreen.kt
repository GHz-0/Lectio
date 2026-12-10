package com.middleware.librolens.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.data.Edition
import com.middleware.librolens.ui.components.CoverImage
import com.middleware.librolens.ui.components.GlassButton
import com.middleware.librolens.ui.components.GlassChip
import com.middleware.librolens.ui.components.GlassIconButton
import com.middleware.librolens.ui.components.GlassSurface
import com.middleware.librolens.ui.components.InfoPill
import com.middleware.librolens.ui.components.SectionTitle
import com.middleware.librolens.ui.components.rememberScreenPadding
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.Lavender
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.Peach
import com.middleware.librolens.ui.theme.Sky
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary
import com.middleware.librolens.ui.theme.TextTertiary
import com.middleware.librolens.util.Citation

@Composable
fun BookDetailScreen(
    book: Book,
    isSaved: Boolean,
    editions: List<Edition>,
    onToggleSave: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onSaveCitation: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(rememberScreenPadding())
    ) {
        GlassIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Volver",
            onClick = onBack
        )
        Spacer(Modifier.height(16.dp))

        // Portada grande desde la esquina superior izquierda hacia el centro; los datos van a la derecha.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .drawBehind {
                        val r = size.maxDimension * 0.75f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(book.accent.copy(alpha = 0.30f), Color.Transparent),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                    }
            ) {
                CoverImage(
                    url = book.coverUrl,
                    contentDescription = "Portada de ${book.title}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f),
                    shape = RoundedCornerShape(2.dp)
                )
            }
            Column(
                modifier = Modifier.weight(0.9f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoPill(Icons.Rounded.DateRange, book.year.takeIf { it > 0 }?.toString() ?: "Año n/d", Lavender)
                InfoPill(Icons.Rounded.Description, book.pages.takeIf { it > 0 }?.let { "$it págs." } ?: "Páginas n/d", Mint)
                InfoPill(Icons.Rounded.Language, book.language, Sky)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = book.title,
            color = TextPrimary,
            fontFamily = FontFamily.Serif,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(text = book.author, color = Lavender, fontSize = 20.sp)

        Spacer(Modifier.height(20.dp))
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sinopsis", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = book.synopsis,
                    color = TextPrimary.copy(alpha = 0.92f),
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (expanded) "Ver menos" else "Ver más",
                    color = Mint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { expanded = !expanded }
                )
                if (book.isbn.isNotBlank()) {
                    Text("ISBN: ${book.isbn}", color = TextTertiary, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        GlassButton(
            text = if (isSaved) "Guardado en Biblioteca" else "Guardar en Biblioteca",
            onClick = onToggleSave,
            accent = Lavender
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Check else Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = if (isSaved) Mint else TextPrimary
            )
        }
        Spacer(Modifier.height(20.dp))
        SectionTitle("Estado de lectura")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassChip("Pendiente", selected = book.progress == 0f, onClick = { onProgressChange(0f) })
            GlassChip("Leyendo", selected = book.progress in 0.01f..0.99f, onClick = { onProgressChange(0.5f) })
            GlassChip("Leído", selected = book.progress >= 1f, onClick = { onProgressChange(1f) })
        }
        Spacer(Modifier.height(12.dp))
        GlassButton(
            text = "Cita Académica",
            onClick = {
                val citation = Citation.apa(book)
                Citation.copy(context, citation)
                onSaveCitation(citation)
                Toast.makeText(context, "Cita copiada y guardada en tu perfil.", Toast.LENGTH_SHORT).show()
            },
            accent = Peach
        ) {
            Text("”", color = TextPrimary, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        }

        if (editions.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            SectionTitle("Otras ediciones")
            Spacer(Modifier.height(12.dp))
            editions.forEach { edition ->
                GlassSurface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    shape = AppShapes.Strip
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(edition.publisher, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${edition.year} · ${edition.language} · ${edition.pages} págs.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
