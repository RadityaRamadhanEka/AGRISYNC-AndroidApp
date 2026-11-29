package com.example.myapplication.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.R
import com.example.myapplication.ui.theme.AgriTheme
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ScanPhase {
    IDLE,
    CAPTURING,
    ANALYZING,
    COMPLETED
}

@Composable
fun PlantScanScreen(
    onBackClick: () -> Unit = {},
    onNavigateToRecommendation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var isFlashOn by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var isFrontCamera by remember { mutableStateOf(false) }

    var scanPhase by remember { mutableStateOf(ScanPhase.IDLE) }
    var scanProgress by remember { mutableFloatStateOf(0f) }
    var showResultSheet by remember { mutableStateOf(false) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageSource by remember { mutableStateOf(ScanImageSource.CAMERA) }
    var scanResult by remember { mutableStateOf<PlantScanResult?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedPermission by remember { mutableStateOf(false) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    fun resetToLiveCamera() {
        showResultSheet = false
        selectedBitmap = null
        scanResult = null
        errorMessage = null
        scanPhase = ScanPhase.IDLE
        scanProgress = 0f
    }

    fun runAnalysisOnBitmap(bitmap: Bitmap, source: ScanImageSource) {
        coroutineScope.launch {
            scanPhase = ScanPhase.ANALYZING
            scanProgress = 0.15f
            showResultSheet = false
            errorMessage = null

            val analysisDeferred = async(Dispatchers.Default) {
                analyzePlantBitmapPreview(bitmap, source)
            }

            val totalSteps = 17
            for (step in 1..totalSteps) {
                delay(50)
                scanProgress = (0.15f + (0.85f * step / totalSteps)).coerceIn(0f, 1f)
            }

            val result = analysisDeferred.await()
            scanProgress = 1.0f
            scanResult = result
            scanPhase = ScanPhase.COMPLETED
            showResultSheet = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasRequestedPermission = true
        hasCameraPermission = isGranted
        if (isGranted) {
            errorMessage = null
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                errorMessage = null
                isFlashOn = false
                scanPhase = ScanPhase.CAPTURING
                val decoded = withContext(Dispatchers.IO) {
                    loadScaledBitmapFromUri(context, uri)
                }
                if (decoded != null) {
                    selectedBitmap = decoded
                    imageSource = ScanImageSource.GALLERY
                    runAnalysisOnBitmap(decoded, ScanImageSource.GALLERY)
                } else {
                    scanPhase = ScanPhase.IDLE
                    errorMessage = "Gagal membaca foto dari galeri. Coba pilih gambar lain."
                }
            }
        }
    }

    fun openGalleryPicker() {
        if (scanPhase == ScanPhase.CAPTURING || scanPhase == ScanPhase.ANALYZING) return
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun captureAndAnalyze() {
        if (scanPhase == ScanPhase.CAPTURING || scanPhase == ScanPhase.ANALYZING) return

        val existingBitmap = selectedBitmap
        if (existingBitmap != null) {
            runAnalysisOnBitmap(existingBitmap, imageSource)
            return
        }

        if (!hasCameraPermission) {
            openGalleryPicker()
            return
        }

        scanPhase = ScanPhase.CAPTURING
        errorMessage = null
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    isFlashOn = false
                    coroutineScope.launch {
                        val bitmap = withContext(Dispatchers.Default) {
                            runCatching { imageProxyToRotatedBitmap(imageProxy) }.getOrNull()
                        }
                        if (bitmap != null) {
                            selectedBitmap = bitmap
                            imageSource = ScanImageSource.CAMERA
                            runAnalysisOnBitmap(bitmap, ScanImageSource.CAMERA)
                        } else {
                            scanPhase = ScanPhase.IDLE
                            errorMessage = "Gagal memproses foto kamera. Coba lagi."
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    scanPhase = ScanPhase.IDLE
                    errorMessage = "Gagal mengambil gambar, coba lagi atau upload dari galeri."
                }
            }
        )
    }

    // Request camera permission automatically on first entry if not yet granted.
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            hasRequestedPermission = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Re-check camera permission whenever returning from Android App Settings.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                hasCameraPermission = granted
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle system Back button consistently with UI state.
    BackHandler {
        when {
            showResultSheet -> resetToLiveCamera()
            selectedBitmap != null -> resetToLiveCamera()
            else -> onBackClick()
        }
    }

    // Live camera stays active ONLY when permission is granted, no photo is shown, and sheet is closed.
    val isCameraActive = hasCameraPermission && selectedBitmap == null && !showResultSheet
    val isBusy = scanPhase == ScanPhase.CAPTURING || scanPhase == ScanPhase.ANALYZING
    val isFlashEnabled = isCameraActive && hasFlashUnit

    LaunchedEffect(isCameraActive, hasFlashUnit) {
        if (!isCameraActive || !hasFlashUnit) {
            isFlashOn = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A120B))
    ) {
        // 1. Background Surface: Captured/Uploaded Photo, Live Camera, or Fallback Leaf
        when {
            selectedBitmap != null -> {
                Image(
                    bitmap = selectedBitmap!!.asImageBitmap(),
                    contentDescription = "Foto Tanaman Terpilih",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            isCameraActive -> {
                CameraPreview(
                    imageCapture = imageCapture,
                    isFlashOn = isFlashOn,
                    isFrontCamera = isFrontCamera,
                    onFlashAvailabilityChanged = { available ->
                        hasFlashUnit = available
                        if (!available) isFlashOn = false
                    },
                    onCameraError = { message ->
                        errorMessage = message
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bayam),
                    contentDescription = "Camera Preview Leaf Fallback",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Edge-only top scrim so the center viewfinder stays crisp and bright.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Edge-only bottom scrim for legible instructions and camera controls.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.82f)
                        )
                    )
                )
        )

        // 2. Main Scan Content Overlay with safe system bar insets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar Header Controls (Back, Title Badge, Flash Toggle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .clickable { onBackClick() },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "AI PLANT SCANNER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .alpha(if (isFlashEnabled) 1f else 0.45f)
                        .clip(CircleShape)
                        .clickable(enabled = isFlashEnabled) {
                            isFlashOn = !isFlashOn
                        },
                    shape = CircleShape,
                    color = if (isFlashOn && isFlashEnabled) {
                        Color(0xFF4ADE80).copy(alpha = 0.3f)
                    } else {
                        Color.Black.copy(alpha = 0.4f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isFlashOn && isFlashEnabled) {
                            Color(0xFF4ADE80)
                        } else {
                            Color.White.copy(alpha = 0.22f)
                        }
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFlashOn && isFlashEnabled) {
                                Icons.Default.FlashOn
                            } else {
                                Icons.Default.FlashOff
                            },
                            contentDescription = "Toggle Flash",
                            tint = if (isFlashOn && isFlashEnabled) Color(0xFF4ADE80) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic Status / Error Pill
            val statusText = when {
                errorMessage != null -> errorMessage!!
                scanPhase == ScanPhase.CAPTURING -> "MENGAMBIL FOTO..."
                scanPhase == ScanPhase.ANALYZING -> "MENGANALISIS VISUAL..."
                selectedBitmap != null && imageSource == ScanImageSource.GALLERY -> "FOTO GALERI"
                selectedBitmap != null -> "HASIL TANGKAPAN"
                hasCameraPermission -> "KAMERA AKTIF • KETUK LAYAR UNTUK FOKUS"
                else -> "IZIN KAMERA DIPERLUKAN"
            }
            val isErrorStatus = errorMessage != null
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isErrorStatus) {
                    Color(0xFF7F1D1D).copy(alpha = 0.85f)
                } else {
                    Color.Black.copy(alpha = 0.5f)
                },
                border = BorderStroke(
                    1.dp,
                    if (isErrorStatus) {
                        Color(0xFFFCA5A5).copy(alpha = 0.6f)
                    } else {
                        Color(0xFF4ADE80).copy(alpha = 0.35f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (isErrorStatus) Color(0xFFFCA5A5) else Color(0xFF4ADE80)
                            )
                    )
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. Central Area: Foreground Permission Card OR Responsive Viewfinder Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (!hasCameraPermission && selectedBitmap == null) {
                    CameraPermissionCard(
                        onRequestPermission = {
                            val activity = context.findActivity()
                            val canAskAgain = !hasRequestedPermission || (
                                activity != null &&
                                    ActivityCompat.shouldShowRequestPermissionRationale(
                                        activity,
                                        Manifest.permission.CAMERA
                                    )
                                )
                            if (canAskAgain) {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            }
                        },
                        onUploadFromGallery = { openGalleryPicker() }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .aspectRatio(1f)
                                .sizeIn(maxWidth = 280.dp, maxHeight = 280.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScanningViewfinderFrame(isScanning = isBusy)
                        }

                        // Analysis Progress Bar (in normal Column flow — zero overlap)
                        AnimatedVisibility(
                            visible = isBusy,
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(180))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(0.76f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (scanPhase == ScanPhase.CAPTURING) {
                                            "MEMUAT GAMBAR..."
                                        } else {
                                            "ANALYZING PLANT..."
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4ADE80),
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = "${(scanProgress * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp),
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF374151).copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(scanProgress.coerceIn(0.05f, 1f))
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            Color(0xFF2E7D32),
                                                            Color(0xFF4ADE80)
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Bottom Instruction & 3-Button Camera Control Row
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                val instructionText = when {
                    isBusy -> "Sedang menganalisis visual daun..."
                    selectedBitmap != null -> "Menampilkan foto • Ketuk tengah untuk analisis ulang"
                    !hasCameraPermission -> "Atau upload foto daun dari galeri untuk uji coba"
                    else -> "Arahkan daun ke bingkai atau upload foto untuk uji coba"
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = instructionText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Gallery Upload Button
                    ScannerActionChipButton(
                        icon = Icons.Default.PhotoLibrary,
                        label = "Galeri",
                        enabled = !isBusy,
                        onClick = { openGalleryPicker() }
                    )

                    // Center: Capture / Analyze Button
                    PulsingShutterButton(
                        isBusy = isBusy,
                        enabled = !isBusy,
                        onClick = { captureAndAnalyze() }
                    )

                    // Right: Flip Camera (live mode) OR Return to Camera (photo mode)
                    if (selectedBitmap != null) {
                        ScannerActionChipButton(
                            icon = Icons.Default.CameraAlt,
                            label = "Kamera",
                            enabled = !isBusy,
                            onClick = { resetToLiveCamera() }
                        )
                    } else {
                        ScannerActionChipButton(
                            icon = Icons.Default.Cameraswitch,
                            label = "Balik",
                            enabled = !isBusy && hasCameraPermission,
                            onClick = {
                                isFlashOn = false
                                isFrontCamera = !isFrontCamera
                            }
                        )
                    }
                }
            }
        }

        // 5. Scan Result Sheet Scrim + Modal
        AnimatedVisibility(
            visible = showResultSheet && scanResult != null,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(200))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        resetToLiveCamera()
                    }
            )
        }

        AnimatedVisibility(
            visible = showResultSheet && scanResult != null,
            enter = slideInVertically(tween(380)) { it } + fadeIn(tween(320)),
            exit = slideOutVertically(tween(280)) { it } + fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            scanResult?.let { result ->
                ScanResultSheet(
                    result = result,
                    capturedBitmap = selectedBitmap,
                    onRetakeCamera = { resetToLiveCamera() },
                    onPickAnotherPhoto = {
                        showResultSheet = false
                        openGalleryPicker()
                    },
                    onViewRecommendation = {
                        showResultSheet = false
                        onNavigateToRecommendation()
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FOREGROUND PERMISSION FALLBACK CARD
// ---------------------------------------------------------------------------
@Composable
private fun CameraPermissionCard(
    onRequestPermission: () -> Unit,
    onUploadFromGallery: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4ADE80).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Izin Kamera",
                    tint = Color(0xFF4ADE80),
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = "Akses Kamera Belum Aktif",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Izinkan kamera untuk memindai daun secara langsung, atau upload foto dari galeri untuk pengujian.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Button(
                onClick = onRequestPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Izinkan Akses Kamera",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onUploadFromGallery,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4ADE80))
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Upload Foto dari Galeri",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SECONDARY CIRCULAR CONTROL BUTTON (GALLERY / FLIP / CAMERA)
// ---------------------------------------------------------------------------
@Composable
private fun ScannerActionChipButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.alpha(if (enabled) 1f else 0.45f)
    ) {
        Surface(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled) { onClick() },
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

// ---------------------------------------------------------------------------
// VIEWFINDER SCANNING FRAME & ANIMATED LASER BAR
// ---------------------------------------------------------------------------
@Composable
fun ScanningViewfinderFrame(isScanning: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "ViewfinderLoop")

    val cornerGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowPulse"
    )

    val laserPosition by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaserBar"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val frameHeight = maxHeight
        val cornerColor = Color(0xFF4ADE80).copy(alpha = cornerGlowAlpha)
        val cornerSize = 36.dp
        val strokeThickness = 4.dp
        val cornerRadius = 14.dp

        // Top Left L-Bracket
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(cornerSize)
                .drawLCornerBracket(cornerColor, strokeThickness, cornerRadius, isTop = true, isLeft = true)
        )

        // Top Right L-Bracket
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(cornerSize)
                .drawLCornerBracket(cornerColor, strokeThickness, cornerRadius, isTop = true, isLeft = false)
        )

        // Bottom Left L-Bracket
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(cornerSize)
                .drawLCornerBracket(cornerColor, strokeThickness, cornerRadius, isTop = false, isLeft = true)
        )

        // Bottom Right L-Bracket
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(cornerSize)
                .drawLCornerBracket(cornerColor, strokeThickness, cornerRadius, isTop = false, isLeft = false)
        )

        // Center Reticle Focus Icon
        Icon(
            imageVector = Icons.Default.FilterCenterFocus,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.Center)
        )

        // Animated Laser Bar (active only during capture/analysis)
        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(3.dp)
                    .offset(y = (frameHeight - 4.dp) * laserPosition)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF4ADE80),
                                Color.Transparent
                            )
                        )
                    )
                    .shadow(10.dp, spotColor = Color(0xFF4ADE80))
            )
        }
    }
}

private fun Modifier.drawLCornerBracket(
    color: Color,
    thickness: Dp,
    cornerRadius: Dp,
    isTop: Boolean,
    isLeft: Boolean
): Modifier {
    return this.drawBehind {
        val strokePx = thickness.toPx()
        val halfStroke = strokePx / 2f
        val r = cornerRadius.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)
        val w = size.width
        val h = size.height

        val path = Path().apply {
            when {
                isTop && isLeft -> {
                    moveTo(halfStroke, h)
                    lineTo(halfStroke, r)
                    quadraticTo(halfStroke, halfStroke, r, halfStroke)
                    lineTo(w, halfStroke)
                }
                isTop && !isLeft -> {
                    moveTo(0f, halfStroke)
                    lineTo(w - r, halfStroke)
                    quadraticTo(w - halfStroke, halfStroke, w - halfStroke, r)
                    lineTo(w - halfStroke, h)
                }
                !isTop && isLeft -> {
                    moveTo(halfStroke, 0f)
                    lineTo(halfStroke, h - r)
                    quadraticTo(halfStroke, h - halfStroke, r, h - halfStroke)
                    lineTo(w, h - halfStroke)
                }
                else -> {
                    moveTo(0f, h - halfStroke)
                    lineTo(w - r, h - halfStroke)
                    quadraticTo(w - halfStroke, h - halfStroke, w - halfStroke, h - r)
                    lineTo(w - halfStroke, 0f)
                }
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

// ---------------------------------------------------------------------------
// PULSING CONCENTRIC RINGS SHUTTER BUTTON
// ---------------------------------------------------------------------------
@Composable
fun PulsingShutterButton(
    isBusy: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ShutterRings")

    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Ring1"
    )

    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RingAlpha1"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(102.dp)
            .alpha(if (enabled || isBusy) 1f else 0.5f)
    ) {
        if (enabled && !isBusy) {
            Box(
                modifier = Modifier
                    .size((70 * ringScale).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2E7D32).copy(alpha = ringAlpha))
                    .border(1.dp, Color(0xFF4ADE80).copy(alpha = ringAlpha), CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(78.dp)
                .clip(CircleShape)
                .border(2.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), CircleShape)
        )

        Surface(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled && !isBusy) { onClick() },
            shape = CircleShape,
            color = Color(0xFF2E7D32),
            shadowElevation = 8.dp
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SCAN RESULT BOTTOM SHEET (DYNAMIC VISUAL DIAGNOSIS REPORT)
// ---------------------------------------------------------------------------
@Composable
fun ScanResultSheet(
    result: PlantScanResult,
    capturedBitmap: Bitmap?,
    onRetakeCamera: () -> Unit,
    onPickAnotherPhoto: () -> Unit,
    onViewRecommendation: () -> Unit
) {
    val bannerBg = when {
        !result.isPlantDetected -> AgriTheme.colors.redAlertBg
        result.isHealthy -> AgriTheme.colors.mintBg
        else -> AgriTheme.colors.yellowWarnBg
    }
    val bannerAccent = when {
        !result.isPlantDetected -> Color(0xFFDC2626)
        result.isHealthy -> AgriTheme.colors.primary
        else -> AgriTheme.colors.orangeAccent
    }
    val statusIcon = when {
        result.isHealthy -> Icons.Default.CheckCircle
        else -> Icons.Default.WarningAmber
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 580.dp),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        color = AgriTheme.colors.surface,
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Drag handle pill bar
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(AgriTheme.colors.grayBorder)
                    .align(Alignment.CenterHorizontally)
            )

            // Header Row: Actual Captured/Uploaded Thumbnail + Title + Source + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (capturedBitmap != null) {
                        Image(
                            bitmap = capturedBitmap.asImageBitmap(),
                            contentDescription = "Preview Hasil Scan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, AgriTheme.colors.border, RoundedCornerShape(14.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AgriTheme.colors.mintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = null,
                                tint = AgriTheme.colors.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = result.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgriTheme.colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AgriTheme.colors.mintBg
                            ) {
                                Text(
                                    text = if (result.source == ScanImageSource.GALLERY) {
                                        "Galeri"
                                    } else {
                                        "Kamera"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AgriTheme.colors.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = result.subtitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = AgriTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(onClick = onRetakeCamera) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = AgriTheme.colors.grayIcon
                    )
                }
            }

            HorizontalDivider(color = AgriTheme.colors.border)

            // Health Status Banner Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = bannerBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "SKOR KESEHATAN VISUAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = bannerAccent,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = result.healthLabel,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = bannerAccent
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = AgriTheme.colors.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = bannerAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = result.badgeText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = bannerAccent
                            )
                        }
                    }
                }
            }

            // 3 Key Metrics Row (SPAD Estimate, Nitrogen, Foliage Area)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScanMetricTile(
                    modifier = Modifier.weight(1f),
                    label = "EST. SPAD",
                    value = result.spadEstimate,
                    icon = Icons.Default.Spa,
                    iconBg = AgriTheme.colors.mintBg,
                    iconTint = AgriTheme.colors.primary
                )

                ScanMetricTile(
                    modifier = Modifier.weight(1f),
                    label = "NITROGEN",
                    value = result.nitrogenStatus,
                    icon = Icons.Default.WaterDrop,
                    iconBg = AgriTheme.colors.blueInfoBg,
                    iconTint = AgriTheme.colors.blueAccent
                )

                ScanMetricTile(
                    modifier = Modifier.weight(1f),
                    label = "AREA DAUN",
                    value = result.foliageCoverage,
                    icon = Icons.Default.Eco,
                    iconBg = AgriTheme.colors.yellowWarnBg,
                    iconTint = AgriTheme.colors.orangeAccent
                )
            }

            // AI Diagnosis / Recommendation Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.background),
                border = BorderStroke(1.dp, AgriTheme.colors.border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AgriTheme.colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Ringkasan Analisis Awal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTheme.colors.textPrimary
                        )
                    }

                    Text(
                        text = result.recommendation,
                        fontSize = 12.sp,
                        color = AgriTheme.colors.textSecondary,
                        lineHeight = 18.sp
                    )
                }
            }

            // Secondary Actions Row: Retake Camera + Upload Another Photo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRetakeCamera,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.2.dp, AgriTheme.colors.grayBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AgriTheme.colors.textPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Scan Ulang",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onPickAnotherPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.2.dp, AgriTheme.colors.primary.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AgriTheme.colors.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Upload Foto",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Primary Action: Go to AI Recommendation
            Button(
                onClick = onViewRecommendation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AgriTheme.colors.primary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "Lihat Rekomendasi AI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SCAN METRIC TILE ITEM
// ---------------------------------------------------------------------------
@Composable
fun ScanMetricTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = AgriTheme.colors.background,
        border = BorderStroke(1.dp, AgriTheme.colors.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = AgriTheme.colors.textMuted,
                letterSpacing = 0.3.sp
            )

            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlantScanScreenPreview() {
    MyApplicationTheme {
        PlantScanScreen()
    }
}

// ---------------------------------------------------------------------------
// CAMERAX PREVIEW COMPOSABLE (LIFECYCLE-SAFE & DISPOSE-CLEAN)
// ---------------------------------------------------------------------------
@SuppressLint("ClickableViewAccessibility")
@Composable
fun CameraPreview(
    imageCapture: ImageCapture,
    isFlashOn: Boolean,
    isFrontCamera: Boolean,
    onFlashAvailabilityChanged: (Boolean) -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var camera by remember { mutableStateOf<Camera?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // Bind CameraX when active and IMMEDIATELY unbind on dispose / lens switch.
    DisposableEffect(lifecycleOwner, isFrontCamera, imageCapture) {
        var isDisposed = false
        var boundProvider: ProcessCameraProvider? = null
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            if (isDisposed) return@addListener

            try {
                val cameraProvider = cameraProviderFuture.get()
                if (isDisposed) return@addListener

                val preview = androidx.camera.core.Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val cameraSelector = selectAvailableCamera(
                    cameraProvider = cameraProvider,
                    preferFront = isFrontCamera
                )

                cameraProvider.unbindAll()
                boundProvider = cameraProvider

                val boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
                camera = boundCamera

                val hasFlash = boundCamera.cameraInfo.hasFlashUnit()
                onFlashAvailabilityChanged(hasFlash)
                if (hasFlash) {
                    boundCamera.cameraControl.enableTorch(isFlashOn)
                }
            } catch (exc: Exception) {
                onFlashAvailabilityChanged(false)
                onCameraError("Kamera tidak dapat diakses. Gunakan upload foto dari galeri.")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            isDisposed = true
            runCatching { camera?.cameraControl?.enableTorch(false) }
            camera = null
            runCatching { boundProvider?.unbindAll() }
            if (boundProvider == null && cameraProviderFuture.isDone) {
                runCatching { cameraProviderFuture.get().unbindAll() }
            }
        }
    }

    // Sync torch toggle with active camera.
    LaunchedEffect(camera, isFlashOn) {
        val activeCamera = camera ?: return@LaunchedEffect
        if (activeCamera.cameraInfo.hasFlashUnit()) {
            runCatching { activeCamera.cameraControl.enableTorch(isFlashOn) }
        }
    }

    // Ensure torch turns off cleanly when app goes into background.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                runCatching { camera?.cameraControl?.enableTorch(false) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Tap-to-focus support on the live viewfinder.
    DisposableEffect(previewView) {
        previewView.setOnTouchListener { view, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val activeCamera = camera
                if (activeCamera != null) {
                    val point = previewView.meteringPointFactory.createPoint(event.x, event.y)
                    val action = FocusMeteringAction.Builder(
                        point,
                        FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                    ).build()
                    runCatching { activeCamera.cameraControl.startFocusAndMetering(action) }
                }
                view.performClick()
            }
            true
        }
        onDispose {
            previewView.setOnTouchListener(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

private fun selectAvailableCamera(
    cameraProvider: ProcessCameraProvider,
    preferFront: Boolean
): CameraSelector {
    val primary = if (preferFront) {
        CameraSelector.DEFAULT_FRONT_CAMERA
    } else {
        CameraSelector.DEFAULT_BACK_CAMERA
    }
    val fallback = if (preferFront) {
        CameraSelector.DEFAULT_BACK_CAMERA
    } else {
        CameraSelector.DEFAULT_FRONT_CAMERA
    }
    return try {
        when {
            cameraProvider.hasCamera(primary) -> primary
            cameraProvider.hasCamera(fallback) -> fallback
            else -> CameraSelector.DEFAULT_BACK_CAMERA
        }
    } catch (_: Exception) {
        CameraSelector.DEFAULT_BACK_CAMERA
    }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
