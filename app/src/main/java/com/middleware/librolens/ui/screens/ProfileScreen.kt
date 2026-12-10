package com.middleware.librolens.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.data.CitationEntity
import com.middleware.librolens.ui.components.GlassSurface
import com.middleware.librolens.ui.components.SectionTitle
import com.middleware.librolens.ui.components.glass
import com.middleware.librolens.ui.components.rememberScreenPadding
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.Lavender
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.Peach
import com.middleware.librolens.ui.theme.Sky
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    books: List<Book>,
    savedIds: List<String>,
    citations: List<CitationEntity>,
    onRemoveCitation: (Long) -> Unit,
) {
    val saved = books.filter { it.id in savedIds }
    val pending = saved.count { it.progress == 0f }
    val reading = saved.count { it.progress > 0f && it.progress < 1f }
    val done = saved.count { it.progress >= 1f }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(rememberScreenPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(64.dp).glass(CircleShape, tint = Peach, fillAlpha = 0.10f, borderAlpha = 0.45f),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = Peach, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.size(16.dp))
            Column {
                Text("Perfil", color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Tu actividad de lectura", color = TextSecondary, fontSize = 15.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Pendientes", pending, Sky, Modifier.weight(1f))
            StatTile("Leyendo", reading, Mint, Modifier.weight(1f))
            StatTile("Leídos", done, Lavender, Modifier.weight(1f))
        }
        SectionTitle("Apoyo escolar")
        Text("Guarda las citas que copies desde la ficha de cada libro y vuelve a consultarlas aquí.", color = TextSecondary, fontSize = 14.sp)
        if (citations.isEmpty()) {
            InfoStrip("Mis citas", "Aún no has guardado citas académicas.", Peach)
        } else {
            citations.forEach { citation ->
                CitationStrip(citation, onRemove = { onRemoveCitation(citation.id) })
            }
        }
        SectionTitle("Acerca de")
        InfoStrip("Datos de libros", "Libros, autores y ediciones consultados en Open Library. Las portadas se sirven desde covers.openlibrary.org.", Sky)
    }
}

@Composable
private fun StatTile(label: String, value: Int, accent: Color, modifier: Modifier = Modifier) {
    GlassSurface(modifier = modifier, shape = AppShapes.Strip, tint = accent, glow = accent, borderAlpha = 0.40f) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value.toString(), color = accent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(label, color = TextSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun CitationStrip(citation: CitationEntity, onRemove: () -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), shape = AppShapes.Strip, glow = Peach) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(citation.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(citation.citation, color = TextSecondary, fontSize = 14.sp, lineHeight = 19.sp)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar cita", tint = Peach)
            }
        }
    }
}

@Composable
private fun InfoStrip(title: String, subtitle: String, accent: Color) {
    GlassSurface(modifier = Modifier.fillMaxWidth(), shape = AppShapes.Strip, glow = accent) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.size(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, fontSize = 14.sp, lineHeight = 19.sp)
            }
        }
    }
}
