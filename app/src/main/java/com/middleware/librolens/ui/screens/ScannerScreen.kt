package com.middleware.librolens.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Rect as AndroidRect
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberStandardBottomSheetState
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.middleware.librolens.data.Book
import com.middleware.librolens.ui.components.GlassButton
import com.middleware.librolens.ui.components.GlassChip
import com.middleware.librolens.ui.components.GlassIconButton
import com.middleware.librolens.ui.components.MatchedBook
import com.middleware.librolens.ui.components.ResultsSheet
import com.middleware.librolens.ui.theme.Mint
import com.middleware.librolens.ui.theme.TextPrimary
import com.middleware.librolens.ui.theme.TextSecondary
import com.middleware.librolens.util.TextMatcher
import java.io.IOException
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max

private const val MODE_BARCODE = "Código de barras"
private const val MODE_COVER = "Portada"

private data class OverlayLine(
    val id: Long,
    val text: String,
    val bounds: Rect,
    val missedFrames: Int = 0,
)

private fun normalizeIsbn13(value: String): String? {
    val digits = value.filter(Char::isDigit)
    if (digits.length != 13 || (!digits.startsWith("978") && !digits.startsWith("979"))) return null
    val checksum = digits.take(12).mapIndexed { index, char ->
        char.digitToInt() * if (index % 2 == 0) 1 else 3
    }.sum()
    return digits.takeIf { (10 - checksum % 10) % 10 == digits.last().digitToInt() }
}

private fun AndroidRect.toComposeRect() = Rect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())

private fun similarBounds(first: Rect, second: Rect): Boolean {
    val centerDistance = (first.center - second.center).getDistance()
    val threshold = max(max(first.width, first.height), max(second.width, second.height)) * 0.55f
    val intersectionWidth = (minOf(first.right, second.right) - maxOf(first.left, second.left)).coerceAtLeast(0f)
    val intersectionHeight = (minOf(first.bottom, second.bottom) - maxOf(first.top, second.top)).coerceAtLeast(0f)
    val intersection = intersectionWidth * intersectionHeight
    val union = first.width * first.height + second.width * second.height - intersection
    return (union > 0 && intersection / union > 0.35f) || centerDistance < threshold
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onClose: () -> Unit,
    onSearchIsbn: suspend (String) -> Book?,
    onSearchCover: suspend (String) -> List<Book>,
    onOpenBook: (Book) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mode by rememberSaveable { mutableStateOf(MODE_BARCODE) }
    var torchEnabled by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }

    val controller = remember(context) { LifecycleCameraController(context) }
    val barcodeScanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_EAN_13).build()
        )
    }
    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val scanScope = rememberCoroutineScope()
    val bottomSheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Hidden,
        skipHiddenState = false
    )

    var lines by remember { mutableStateOf(emptyList<OverlayLine>()) }
    var selectedLineIds by remember { mutableStateOf(emptySet<Long>()) }
    var nextLineId by remember { mutableStateOf(1L) }
    var autoSelected by remember { mutableStateOf(false) }
    var dragSelection by remember { mutableStateOf<Rect?>(null) }
    var barcodeBounds by remember { mutableStateOf<Rect?>(null) }
    var barcodeMessage by remember { mutableStateOf<String?>(null) }
    var searchText by rememberSaveable { mutableStateOf("") }
    var matchedBooks by remember { mutableStateOf(emptyList<MatchedBook>()) }
    var resultTitle by remember { mutableStateOf<String?>(null) }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var resultLoading by remember { mutableStateOf(false) }
    var barcodeBook by remember { mutableStateOf<Book?>(null) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val isSheetVisible = bottomSheetState.currentValue != SheetValue.Hidden ||
        bottomSheetState.targetValue != SheetValue.Hidden

    val selectedText = remember(lines, selectedLineIds) {
        lines.asSequence()
            .filter { it.id in selectedLineIds }
            .sortedBy { it.bounds.top }
            .joinToString(" ") { it.text }
            .take(160)
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(mode) {
        lines = emptyList()
        selectedLineIds = emptySet()
        autoSelected = false
        barcodeBounds = null
        barcodeMessage = null
        searchText = ""
    }

    LaunchedEffect(selectedText) {
        if (searchText != selectedText) searchText = selectedText
    }

    fun startTextSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isBlank()) return
        searchJob?.cancel()
        searchJob = scanScope.launch {
            resultTitle = cleaned
            resultMessage = null
            barcodeBook = null
            matchedBooks = emptyList()
            resultLoading = true
            bottomSheetState.show()
            try {
                val found = onSearchCover(cleaned)
                matchedBooks = found.map { MatchedBook(it, TextMatcher.similarity(cleaned, it.title)) }
                    .sortedByDescending(MatchedBook::similarity)
                    .take(8)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IOException) {
                resultMessage = "Sin conexión a internet."
            } catch (_: Exception) {
                resultMessage = "Sin conexión a internet."
            } finally {
                if (currentCoroutineContext().isActive) resultLoading = false
            }
        }
    }

    LaunchedEffect(searchText, mode) {
        searchJob?.cancel()
        if (mode != MODE_COVER || searchText.isBlank()) return@LaunchedEffect
        delay(600)
        startTextSearch(searchText)
    }

    val lastAnalysisAt = remember(mode) { AtomicLong(0L) }
    val lastBarcodeTimes = remember { mutableMapOf<String, Long>() }
    val textAnalyzer = remember(mode, textRecognizer) {
        MlKitAnalyzer(
            listOf(textRecognizer),
            CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
            ContextCompat.getMainExecutor(context)
        ) { result ->
            val now = SystemClock.elapsedRealtime()
            val previousTime = lastAnalysisAt.get()
            if (now - previousTime < 500L || !lastAnalysisAt.compareAndSet(previousTime, now)) {
                return@MlKitAnalyzer
            }
            val recognized = result?.getValue(textRecognizer)?.textBlocks.orEmpty()
                .flatMap { block -> block.lines.mapNotNull { line ->
                    val text = line.text.trim()
                    val box = line.boundingBox
                    if (box == null || !TextMatcher.isUsableLine(text)) null
                    else text to box.toComposeRect()
                } }
            if (recognized.isEmpty()) {
                val remaining = lines.filter { it.missedFrames < 1 }
                    .map { it.copy(missedFrames = it.missedFrames + 1) }
                lines = remaining
                selectedLineIds = selectedLineIds.intersect(remaining.map(OverlayLine::id).toSet())
                return@MlKitAnalyzer
            }

            val previousLines = lines
            val claimed = mutableSetOf<Long>()
            val current = recognized.map { (text, bounds) ->
                val match = previousLines.firstOrNull { it.id !in claimed && similarBounds(it.bounds, bounds) }
                if (match != null) {
                    claimed += match.id
                    match.copy(text = text, bounds = bounds, missedFrames = 0)
                } else {
                    OverlayLine(nextLineId++, text, bounds)
                }
            }.toMutableList()
            previousLines.filter { it.id !in claimed && it.missedFrames < 1 }
                .forEach { current += it.copy(missedFrames = it.missedFrames + 1) }
            lines = current
            if (!autoSelected) {
                selectedLineIds = current.sortedByDescending { it.bounds.height }
                    .take(3)
                    .sortedBy { it.bounds.top }
                    .map { it.id }
                    .toSet()
                autoSelected = true
            }
        }
    }

    val barcodeAnalyzer = remember(mode, barcodeScanner) {
        MlKitAnalyzer(
            listOf(barcodeScanner),
            CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
            ContextCompat.getMainExecutor(context)
        ) { result ->
            val now = SystemClock.elapsedRealtime()
            val previousTime = lastAnalysisAt.get()
            if (now - previousTime < 500L || !lastAnalysisAt.compareAndSet(previousTime, now)) {
                return@MlKitAnalyzer
            }
            val candidates = result?.getValue(barcodeScanner).orEmpty()
            val valid = candidates.firstNotNullOfOrNull { barcode ->
                barcode.rawValue?.let(::normalizeIsbn13)?.let { isbn -> isbn to barcode.boundingBox?.toComposeRect() }
            } ?: return@MlKitAnalyzer
            val isbn = valid.first
            barcodeBounds = valid.second
            val lastSeen = lastBarcodeTimes[isbn]
            if (lastSeen != null && now - lastSeen < 3_000L) return@MlKitAnalyzer
            lastBarcodeTimes[isbn] = now
            searchJob?.cancel()
            searchJob = scanScope.launch {
                resultLoading = true
                resultMessage = null
                resultTitle = "ISBN $isbn"
                barcodeBook = null
                matchedBooks = emptyList()
                bottomSheetState.show()
                try {
                    val found = onSearchIsbn(isbn)
                    if (found == null) {
                        bottomSheetState.hide()
                        barcodeMessage = "No encontré ese ISBN en Open Library. Prueba con el modo Portada."
                        delay(3_000)
                        barcodeMessage = null
                    } else {
                        barcodeBook = found
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    bottomSheetState.hide()
                    barcodeMessage = "Sin conexión a internet."
                    delay(3_000)
                    barcodeMessage = null
                } finally {
                    if (currentCoroutineContext().isActive) resultLoading = false
                }
            }
        }
    }

    LaunchedEffect(permissionGranted, mode, lifecycleOwner, isSheetVisible) {
        if (permissionGranted) {
            controller.cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            controller.bindToLifecycle(lifecycleOwner)
            if (isSheetVisible) {
                controller.clearImageAnalysisAnalyzer()
            } else {
                val activeAnalyzer = if (mode == MODE_COVER) textAnalyzer else barcodeAnalyzer
                controller.setImageAnalysisAnalyzer(ContextCompat.getMainExecutor(context), activeAnalyzer)
            }
        } else {
            controller.clearImageAnalysisAnalyzer()
        }
    }

    DisposableEffect(controller, barcodeScanner, textRecognizer) {
        onDispose {
            controller.clearImageAnalysisAnalyzer()
            controller.unbind()
            barcodeScanner.close()
            textRecognizer.close()
            searchJob?.cancel()
        }
    }

    ResultsSheet(
        sheetState = bottomSheetState,
        title = resultTitle,
        results = matchedBooks,
        loading = resultLoading,
        message = resultMessage,
        barcodeBook = barcodeBook,
        onRetry = {
            searchJob?.cancel()
            searchText = ""
            selectedLineIds = emptySet()
            matchedBooks = emptyList()
            resultTitle = null
            resultMessage = null
            barcodeBook = null
            scanScope.launch { bottomSheetState.hide() }
        },
        onOpenBook = onOpenBook,
        cameraContent = {
            Box(Modifier.fillMaxSize().background(Color(0xFF05070B))) {
                if (permissionGranted) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            PreviewView(viewContext).also { preview ->
                                preview.scaleType = PreviewView.ScaleType.FILL_CENTER
                                preview.controller = controller
                            }
                        },
                        update = { it.controller = controller }
                    )
                }

                Canvas(
                    modifier = Modifier.fillMaxSize().pointerInput(mode, lines, selectedLineIds) {
                        if (mode != MODE_COVER) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var current = down.position
                            var dragged = false
                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.first()
                                current = change.position
                                if ((current - down.position).getDistance() > viewConfiguration.touchSlop) {
                                    dragged = true
                                    dragSelection = Rect(
                                        minOf(down.position.x, current.x),
                                        minOf(down.position.y, current.y),
                                        maxOf(down.position.x, current.x),
                                        maxOf(down.position.y, current.y)
                                    )
                                }
                                change.consume()
                            } while (event.changes.any { it.pressed })

                            dragSelection = null
                            if (dragged) {
                                val selection = Rect(
                                    minOf(down.position.x, current.x),
                                    minOf(down.position.y, current.y),
                                    maxOf(down.position.x, current.x),
                                    maxOf(down.position.y, current.y)
                                )
                                selectedLineIds = lines.filter { selection.contains(it.bounds.center) }.map { it.id }.toSet()
                            } else {
                                val hit = lines.firstOrNull { it.bounds.contains(down.position) }
                                if (hit != null) {
                                    selectedLineIds = if (hit.id in selectedLineIds) selectedLineIds - hit.id else selectedLineIds + hit.id
                                }
                            }
                        }
                    }
                ) {
                    if (mode == MODE_COVER) {
                        lines.forEach { line ->
                            val selected = line.id in selectedLineIds
                            val bounds = line.bounds
                            drawRoundRect(
                                color = if (selected) Mint.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                                topLeft = Offset(bounds.left, bounds.top),
                                size = androidx.compose.ui.geometry.Size(bounds.width, bounds.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                            )
                            drawRoundRect(
                                color = if (selected) Mint else Mint.copy(alpha = 0.9f),
                                topLeft = Offset(bounds.left, bounds.top),
                                size = androidx.compose.ui.geometry.Size(bounds.width, bounds.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                                style = Stroke(if (selected) 2.5.dp.toPx() else 1.5.dp.toPx())
                            )
                        }
                    } else {
                        barcodeBounds?.let { bounds ->
                            drawRoundRect(
                                color = Mint.copy(alpha = 0.9f),
                                topLeft = Offset(bounds.left, bounds.top),
                                size = androidx.compose.ui.geometry.Size(bounds.width, bounds.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                                style = Stroke(2.dp.toPx())
                            )
                        }
                    }
                    dragSelection?.let { selection ->
                        drawRect(Color.White.copy(alpha = 0.08f), Offset(selection.left, selection.top), androidx.compose.ui.geometry.Size(selection.width, selection.height))
                        drawRect(Mint, Offset(selection.left, selection.top), androidx.compose.ui.geometry.Size(selection.width, selection.height), style = Stroke(1.5.dp.toPx()))
                    }

                    val frameWidth = size.width * 0.82f
                    val frameHeight = size.height * 0.42f
                    val left = (size.width - frameWidth) / 2f
                    val top = (size.height - frameHeight) / 2f
                    val len = 40.dp.toPx()
                    val stroke = 5.dp.toPx()
                    fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                        drawLine(Mint, Offset(x, y), Offset(x + dx * len, y), stroke, cap = StrokeCap.Round)
                        drawLine(Mint, Offset(x, y), Offset(x, y + dy * len), stroke, cap = StrokeCap.Round)
                    }
                    corner(left, top, 1f, 1f)
                    corner(left + frameWidth, top, -1f, 1f)
                    corner(left, top + frameHeight, 1f, -1f)
                    corner(left + frameWidth, top + frameHeight, -1f, -1f)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
                        .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(Icons.Rounded.Close, "Cerrar escáner", onClose)
                    Spacer(Modifier.weight(1f))
                    GlassIconButton(
                        if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        if (torchEnabled) "Apagar linterna" else "Encender linterna",
                        onClick = {
                            torchEnabled = !torchEnabled
                            controller.cameraControl?.enableTorch(torchEnabled)
                        }
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassChip(MODE_BARCODE, selected = mode == MODE_BARCODE, onClick = { mode = MODE_BARCODE })
                        GlassChip(MODE_COVER, selected = mode == MODE_COVER, onClick = { mode = MODE_COVER })
                    }

                    if (!permissionGranted) {
                        GlassButton("Dar permiso a la cámara", onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) })
                    } else if (mode == MODE_COVER) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BasicTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                textStyle = TextStyle(color = TextPrimary, fontSize = 15.sp),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(Mint),
                                decorationBox = { inner ->
                                    Box {
                                        if (searchText.isBlank()) {
                                            Text(
                                                "Toca el texto que quieres buscar",
                                                color = TextSecondary,
                                                fontSize = 14.sp
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                            GlassButton(
                                "Buscar",
                                onClick = { startTextSearch(searchText) },
                                accent = Mint
                            )
                        }
                    } else if (barcodeMessage != null) {
                        Text(
                            barcodeMessage.orEmpty(),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .background(Color(0xCC0E1520)).padding(12.dp),
                            color = TextPrimary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    )
}
