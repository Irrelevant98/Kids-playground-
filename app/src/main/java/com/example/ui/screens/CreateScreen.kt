package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CreationItem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PrivacyPill
import com.example.viewmodel.PlaygroundViewModel
import kotlinx.coroutines.delay
import java.io.File

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
)

private data class StickerStamp(
    val label: String,
    val xFrac: Float,
    val yFrac: Float,
    val color: Color,
    val isText: Boolean = false,
)

@Composable
fun CreateScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val creations by viewModel.creations.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Create", style = MaterialTheme.typography.displaySmall)
                    Text(
                        "Saved privately on this device • Never auto-uploaded",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onOpenAdultGate) {
                    Icon(Icons.Filled.Lock, contentDescription = "Adult Controls")
                }
            }

            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Draw") },
                    icon = { Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Camera") },
                    icon = { Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Projects (${creations.size})") },
                    icon = { Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
            }

            when (selectedTab) {
                0 -> DrawingStudioTab(
                    onSaveDrawing = { bmp, title, folder ->
                        viewModel.saveDrawing(bmp, title, folder)
                    },
                )
                1 -> CameraRecorderTab(
                    createOutputFile = viewModel::createVideoOutputFile,
                    onVideoSaved = { path, title -> viewModel.saveRecordedVideo(path, title) },
                )
                2 -> ProjectsGalleryTab(
                    creations = creations,
                    sharingAllowed = prefs.sharingAllowed,
                    onToggleShare = viewModel::toggleCreationShared,
                    onRename = viewModel::renameCreation,
                    onDelete = viewModel::deleteCreation,
                )
            }
        }
    }
}

@Composable
private fun DrawingStudioTab(
    onSaveDrawing: (Bitmap, String, String) -> Unit,
) {
    val palette = remember {
        listOf(
            Color(0xFF14182B),
            Color(0xFF3762FE),
            Color(0xFFFF5D73),
            Color(0xFF14B894),
            Color(0xFFFFB020),
            Color(0xFF7B61FF),
            Color(0xFF0EA5E9),
            Color(0xFFFFFFFF),
        )
    }
    val canvasBackgrounds = remember {
        listOf(
            "Paper" to Color(0xFFFFFFFF),
            "Sky" to Color(0xFFE7F0FF),
            "Sunset" to Color(0xFFFFECE5),
            "Mint" to Color(0xFFE4FAF3),
            "Night" to Color(0xFF14182B),
        )
    }
    val stickerChoices = remember { listOf("★", "⚡", "♥", "♪", "◆", "☀", "✿", "▲") }

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var brushColor by remember { mutableStateOf(Color(0xFF3762FE)) }
    var brushWidth by remember { mutableFloatStateOf(14f) }
    var isEraser by remember { mutableStateOf(false) }
    var bgIndex by remember { mutableIntStateOf(0) }
    val stamps = remember { mutableStateListOf<StickerStamp>() }
    var pendingSticker by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 600)) }

    var showTextDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    val currentBg = canvasBackgrounds[bgIndex].second

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(currentBg)
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                .onSizeChanged { canvasSize = it },
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(pendingSticker, brushColor, brushWidth, isEraser, currentBg) {
                        if (pendingSticker != null) {
                            detectTapGestures { offset ->
                                val w = size.width.coerceAtLeast(1)
                                val h = size.height.coerceAtLeast(1)
                                stamps.add(
                                    StickerStamp(
                                        label = pendingSticker!!,
                                        xFrac = offset.x / w,
                                        yFrac = offset.y / h,
                                        color = brushColor,
                                        isText = pendingSticker!!.length > 2,
                                    ),
                                )
                                pendingSticker = null
                            }
                        } else {
                            detectDragGestures(
                                onDragStart = { offset -> activePoints = listOf(offset) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints = activePoints + change.position
                                },
                                onDragEnd = {
                                    if (activePoints.isNotEmpty()) {
                                        strokes.add(
                                            DrawStroke(
                                                points = activePoints,
                                                color = if (isEraser) currentBg else brushColor,
                                                width = if (isEraser) brushWidth * 2f else brushWidth,
                                            ),
                                        )
                                    }
                                    activePoints = emptyList()
                                },
                            )
                        }
                    }
                    .testTag("drawing_canvas"),
            ) {
                fun drawStroke(stroke: DrawStroke) {
                    if (stroke.points.size < 2) {
                        stroke.points.firstOrNull()?.let {
                            drawCircle(stroke.color, stroke.width / 2f, it)
                        }
                        return
                    }
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        for (i in 1 until stroke.points.size) {
                            lineTo(stroke.points[i].x, stroke.points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                strokes.forEach { drawStroke(it) }
                if (activePoints.isNotEmpty()) {
                    drawStroke(
                        DrawStroke(
                            points = activePoints,
                            color = if (isEraser) currentBg else brushColor,
                            width = if (isEraser) brushWidth * 2f else brushWidth,
                        ),
                    )
                }

                // Draw sticker & text stamps
                stamps.forEach { stamp ->
                    val paint = Paint().apply {
                        isAntiAlias = true
                        color = stamp.color.toArgb()
                        textSize = if (stamp.isText) 48f else 84f
                        typeface = Typeface.DEFAULT_BOLD
                        textAlign = Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        stamp.label,
                        stamp.xFrac * size.width,
                        stamp.yFrac * size.height,
                        paint,
                    )
                }
            }

            if (pendingSticker != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(10.dp),
                ) {
                    Text(
                        "Tap canvas to place \"$pendingSticker\"",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Color & tool strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(palette) { color ->
                val selected = !isEraser && brushColor == color
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        )
                        .clickable {
                            brushColor = color
                            isEraser = false
                        },
                )
            }
            item {
                FilterChip(
                    selected = isEraser,
                    onClick = { isEraser = !isEraser },
                    label = { Text("Eraser") },
                    leadingIcon = { Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
            items(stickerChoices) { st ->
                Surface(
                    shape = CircleShape,
                    color = if (pendingSticker == st) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { pendingSticker = if (pendingSticker == st) null else st },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(st, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // Brush size + quick actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Size", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = brushWidth,
                onValueChange = { brushWidth = it },
                valueRange = 4f..42f,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = { bgIndex = (bgIndex + 1) % canvasBackgrounds.size },
                contentPadding = PaddingValues(horizontal = 10.dp),
            ) {
                Text(canvasBackgrounds[bgIndex].first, maxLines = 1)
            }
            IconButton(onClick = { showTextDialog = true }) {
                Icon(Icons.Filled.TextFields, contentDescription = "Add text stamp")
            }
            IconButton(onClick = {
                if (stamps.isNotEmpty()) stamps.removeAt(stamps.lastIndex)
                else if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
            }) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
            }
            IconButton(onClick = {
                strokes.clear()
                stamps.clear()
            }) {
                Icon(Icons.Filled.Clear, contentDescription = "Clear canvas")
            }
        }

        Button(
            onClick = { showSaveDialog = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_drawing_button"),
        ) {
            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save Drawing Locally")
        }
    }

    if (showTextDialog) {
        var textInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Add Text Sticker") },
            text = {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it.take(24) },
                    label = { Text("Short word or title") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textInput.isNotBlank()) pendingSticker = textInput.trim()
                        showTextDialog = false
                    },
                ) { Text("Place") }
            },
            dismissButton = {
                TextButton(onClick = { showTextDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showSaveDialog) {
        var title by remember { mutableStateOf("My Sketch") }
        var folder by remember { mutableStateOf("My Projects") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Artwork") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = folder,
                        onValueChange = { folder = it },
                        label = { Text("Folder") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bmp = renderCanvasToBitmap(
                            width = canvasSize.width.coerceAtLeast(320),
                            height = canvasSize.height.coerceAtLeast(320),
                            background = currentBg,
                            strokes = strokes.toList(),
                            stamps = stamps.toList(),
                        )
                        onSaveDrawing(bmp, title, folder)
                        showSaveDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            },
        )
    }
}

private fun renderCanvasToBitmap(
    width: Int,
    height: Int,
    background: Color,
    strokes: List<DrawStroke>,
    stamps: List<StickerStamp>,
): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    c.drawColor(background.toArgb())
    strokes.forEach { s ->
        val p = Paint().apply {
            isAntiAlias = true
            color = s.color.toArgb()
            strokeWidth = s.width
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        if (s.points.size < 2) {
            s.points.firstOrNull()?.let { c.drawCircle(it.x, it.y, s.width / 2f, p) }
        } else {
            val path = android.graphics.Path().apply {
                moveTo(s.points.first().x, s.points.first().y)
                for (i in 1 until s.points.size) {
                    lineTo(s.points[i].x, s.points[i].y)
                }
            }
            c.drawPath(path, p)
        }
    }
    stamps.forEach { st ->
        val p = Paint().apply {
            isAntiAlias = true
            color = st.color.toArgb()
            textSize = if (st.isText) 48f else 84f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        c.drawText(st.label, st.xFrac * width, st.yFrac * height, p)
    }
    return bmp
}

@SuppressLint("MissingPermission")
@Composable
private fun CameraRecorderTab(
    createOutputFile: () -> File,
    onVideoSaved: (String, String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasAudio by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        hasCamera = result[Manifest.permission.CAMERA] == true
        hasAudio = result[Manifest.permission.RECORD_AUDIO] == true
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var clipTitle by remember { mutableStateOf("Studio Clip") }

    LaunchedEffect(isRecording) {
        if (!isRecording) {
            elapsedSec = 0
            return@LaunchedEffect
        }
        while (isRecording) {
            delay(1000L)
            elapsedSec++
        }
    }

    DisposableEffect(Unit) {
        onDispose { activeRecording?.stop() }
    }

    if (!hasCamera) {
        EmptyStatePanel(
            icon = Icons.Filled.Videocam,
            title = "Camera Studio",
            subtitle = "Allow camera access to record short videos saved strictly on this device. No cloud uploads or public sharing.",
            actionLabel = "Enable Camera",
            onAction = {
                permLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            },
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OutlinedTextField(
            value = clipTitle,
            onValueChange = { clipTitle = it },
            label = { Text("Clip Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF101324)),
        ) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                update = { previewView ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    cameraProviderFuture.addListener({
                        runCatching {
                            val provider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val recorder = Recorder.Builder()
                                .setQualitySelector(QualitySelector.from(Quality.HD))
                                .build()
                            val capture = VideoCapture.withOutput(recorder)
                            videoCapture = capture

                            val selector = CameraSelector.Builder()
                                .requireLensFacing(lensFacing)
                                .build()
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                        }
                    }, ContextCompat.getMainExecutor(context))
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isRecording) {
                Surface(
                    color = Color(0xFFD92D4A),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(14.dp),
                ) {
                    Text(
                        "REC • ${elapsedSec}s",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (!isRecording) {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    }
                },
            ) {
                Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera")
            }

            Button(
                onClick = {
                    val vc = videoCapture ?: return@Button
                    if (isRecording) {
                        activeRecording?.stop()
                        activeRecording = null
                        isRecording = false
                    } else {
                        val file = createOutputFile()
                        val outOptions = FileOutputOptions.Builder(file).build()
                        var pending = vc.output.prepareRecording(context, outOptions)
                        if (hasAudio) {
                            pending = pending.withAudioEnabled()
                        }
                        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
                            if (event is VideoRecordEvent.Finalize) {
                                isRecording = false
                                if (!event.hasError()) {
                                    onVideoSaved(file.absolutePath, clipTitle)
                                }
                            }
                        }
                        isRecording = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) Color(0xFFD92D4A) else MaterialTheme.colorScheme.primary,
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                modifier = Modifier.testTag("camera_record_button"),
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.FiberManualRecord,
                    contentDescription = null,
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isRecording) "Stop & Save" else "Record Video")
            }

            PrivacyPill(text = "Local Only")
        }
    }
}

@Composable
private fun ProjectsGalleryTab(
    creations: List<CreationItem>,
    sharingAllowed: Boolean,
    onToggleShare: (CreationItem) -> Unit,
    onRename: (CreationItem, String, String) -> Unit,
    onDelete: (CreationItem) -> Unit,
) {
    val folders = remember(creations) {
        listOf("All") + creations.map { it.folder }.distinct()
    }
    var selectedFolder by remember { mutableStateOf("All") }
    var editingItem by remember { mutableStateOf<CreationItem?>(null) }

    val filtered = remember(creations, selectedFolder) {
        if (selectedFolder == "All") creations else creations.filter { it.folder == selectedFolder }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(folders) { f ->
                FilterChip(
                    selected = f == selectedFolder,
                    onClick = { selectedFolder = f },
                    label = { Text(f) },
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Filled.AddReaction,
                title = "No creations saved yet",
                subtitle = "Head to Draw or Camera to make something awesome. Everything stays privately on your device.",
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { item ->
                    val bitmap = remember(item.filePath, item.type) {
                        if (item.type == "DRAWING" && File(item.filePath).exists()) {
                            runCatching { BitmapFactory.decodeFile(item.filePath)?.asImageBitmap() }.getOrNull()
                        } else null
                    }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        Icons.Filled.Videocam,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                item.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            PrivacyPill(
                                text = if (item.sharedWithFriends) "Shared" else "Private",
                                isShared = item.sharedWithFriends,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                IconButton(
                                    onClick = { onToggleShare(item) },
                                    enabled = sharingAllowed || item.sharedWithFriends,
                                ) {
                                    Icon(
                                        Icons.Filled.Group,
                                        contentDescription = if (item.sharedWithFriends) "Make private" else "Share with approved friends",
                                        tint = if (item.sharedWithFriends) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { editingItem = item }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Rename project")
                                }
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete project",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        var newTitle by remember { mutableStateOf(item.title) }
        var newFolder by remember { mutableStateOf(item.folder) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Organize Project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title") })
                    OutlinedTextField(value = newFolder, onValueChange = { newFolder = it }, label = { Text("Folder") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRename(item, newTitle, newFolder)
                    editingItem = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            },
        )
    }
}
