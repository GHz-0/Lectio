package com.middleware.librolens.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.middleware.librolens.data.Book
import com.middleware.librolens.ui.theme.AppShapes
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary

data class MatchedBook(val book: Book, val similarity: Double)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsSheet(
    sheetState: SheetState,
    title: String?,
    results: List<MatchedBook>,
    loading: Boolean,
    message: String?,
    barcodeBook: Book?,
    onRetry: () -> Unit,
    onOpenBook: (Book) -> Unit,
    cameraContent: @Composable () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = (configuration.screenHeightDp * 0.4f).dp,
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContainerColor = Color(0xF20E1520),
        sheetContentColor = TextPrimary,
        sheetDragHandle = { BottomSheetDefaults.DragHandle(color = Mint.copy(alpha = 0.8f)) },
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        fillAlpha = 0.10f,
                        borderAlpha = 0.25f
                    )
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (barcodeBook != null) {
                    Text("Libro encontrado", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    ResultBookCard(
                        result = MatchedBook(barcodeBook, 1.0),
                        onClick = { onOpenBook(barcodeBook) }
                    )
                    GlassButton("Abrir ficha", onClick = { onOpenBook(barcodeBook) }, accent = Mint)
                } else {
                    Text(
                        text = title?.let { "Resultados para «$it»" } ?: "Resultados",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    when {
                        loading -> Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = Mint, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(12.dp))
                            Text("Buscando…", color = TextSecondary, fontSize = 16.sp)
                        }
                        message != null -> Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(message, color = TextSecondary, fontSize = 15.sp)
                            GlassButton("Buscar de nuevo", onClick = onRetry, accent = Mint)
                        }
                        results.isEmpty() -> Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                "No se encontró ningún libro. Elige otro texto en la imagen, mueve la cámara o busca con mejor luz.",
                                color = TextSecondary,
                                fontSize = 15.sp
                            )
                            GlassButton("Buscar de nuevo", onClick = onRetry, accent = Mint)
                        }
                        else -> LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.height(460.dp)
                        ) {
                            items(results.take(8), key = { it.book.id }) { result ->
                                ResultBookCard(result = result, onClick = { onOpenBook(result.book) })
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            cameraContent()
        }
    }
}

@Composable
private fun ResultBookCard(result: MatchedBook, onClick: () -> Unit) {
    val confident = result.similarity >= 0.6
    val badgeColor = if (confident) Mint else Color(0xFFFFC66D)
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Strip,
        tint = badgeColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverImage(
                url = result.book.coverUrl,
                contentDescription = "Portada de ${result.book.title}",
                modifier = Modifier.size(width = 48.dp, height = 72.dp)
            )
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    result.book.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    result.book.author,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(result.book.year.takeIf { it > 0 }?.toString() ?: "Año no disponible", color = TextSecondary, fontSize = 12.sp)
            }
            Text(
                if (confident) "Coincide" else "Revisar",
                modifier = Modifier
                    .glass(RoundedCornerShape(50), tint = badgeColor, fillAlpha = 0.16f)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                color = badgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
