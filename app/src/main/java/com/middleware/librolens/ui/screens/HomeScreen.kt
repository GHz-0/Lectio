package com.middleware.librolens.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.data.Category
import com.middleware.librolens.data.SampleData
import com.middleware.librolens.ui.components.BookStrip
import com.middleware.librolens.ui.components.CoverImage
import com.middleware.librolens.ui.components.GlassSearchBar
import com.middleware.librolens.ui.components.GlassSurface
import com.middleware.librolens.ui.components.ProgressBar
import com.middleware.librolens.ui.components.SectionTitle
import com.middleware.librolens.ui.components.rememberScreenPadding
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    books: List<Book>,
    savedIds: List<String>,
    onOpenBook: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onSearchClick: () -> Unit,
    onScanClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
) {
    val reading = remember(books) { books.filter { it.progress > 0f && it.progress < 1f } }
    val categoryRows = remember { SampleData.categories.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = rememberScreenPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Hola, lector", color = TextSecondary, fontSize = 16.sp)
                Text(
                    "¿Qué vas a leer hoy?",
                    color = TextPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            GlassSearchBar(
                query = "",
                onQueryChange = {},
                onScanClick = onScanClick,
                enabled = false,
                onClick = onSearchClick
            )
        }
        item { SectionTitle("Continuar leyendo") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(reading, key = { it.id }) { book ->
                    ContinueCard(book) { onOpenBook(book.id) }
                }
            }
        }
        item { SectionTitle("Explora por tema") }
        items(categoryRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { category ->
                    CategoryTile(
                        category = category,
                        count = books.count { it.category == category.name },
                        modifier = Modifier.weight(1f)
                    ) { onCategoryClick(category.name) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item { SectionTitle("Recomendados") }
        items(books.take(3), key = { it.id }) { book ->
            BookStrip(
                book = book,
                isSaved = book.id in savedIds,
                onClick = { onOpenBook(book.id) },
                onSaveClick = { onToggleSave(book.id) }
            )
        }
    }
}

@Composable
private fun ContinueCard(book: Book, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(128.dp)
            .clip(AppShapes.Strip)
            .clickable(onClick = onClick)
    ) {
        CoverImage(
            url = book.coverUrl,
            contentDescription = "Portada de ${book.title}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = book.title,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        ProgressBar(
            progress = book.progress,
            color = book.accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )
    }
}

@Composable
private fun CategoryTile(
    category: Category,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = modifier.height(84.dp),
        shape = AppShapes.Strip,
        tint = category.accent,
        glow = category.accent,
        borderAlpha = 0.40f,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = category.name,
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (count == 1) "1 libro" else "$count libros",
                color = category.accent,
                fontSize = 14.sp
            )
        }
    }
}
