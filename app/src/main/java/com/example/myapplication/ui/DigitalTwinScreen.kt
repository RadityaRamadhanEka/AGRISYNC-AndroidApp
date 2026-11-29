package com.example.myapplication.ui

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.R
import com.example.myapplication.data.DigitalTwinControlState
import com.example.myapplication.ui.theme.AgriTheme
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.io.ByteArrayInputStream
import kotlinx.coroutines.delay

// Digital Twin Theme Colors (theme-aware: follow AgriTheme light/dark)
val AgriDarkSystemHealth: Color
    @Composable get() = AgriTheme.colors.greenDeep
val AgriToggleActiveTrack: Color
    @Composable get() = AgriTheme.colors.accent
val AgriToggleActiveThumb = Color.White
val AgriToggleInactiveTrack: Color
    @Composable get() = AgriTheme.colors.grayBorder

@Composable
fun DigitalTwinScreen(
    onBackClick: () -> Unit = {},
    onNavigateHome: () -> Unit = onBackClick,
    onNavigateControl: () -> Unit = {},
    onNavigateAnalytics: () -> Unit = {},
    onNavigatePetani: () -> Unit = {},
    onScanClick: () -> Unit = {},
    controlState: DigitalTwinControlState? = null,
    onControlStateChange: ((DigitalTwinControlState) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isFullscreenOpen by remember { mutableStateOf(false) }
    var localControlState by remember { mutableStateOf(DigitalTwinControlState()) }
    val activeControlState = controlState ?: localControlState
    val updateControlState: (DigitalTwinControlState) -> Unit = { updated ->
        if (onControlStateChange != null) {
            onControlStateChange(updated)
        } else {
            localControlState = updated
        }
    }

    BackHandler(enabled = isFullscreenOpen) {
        isFullscreenOpen = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AgriBgColor,
            bottomBar = {
                AgriSyncBottomBar(
                    selectedTab = 1, // Tab "Kontrol"
                    onTabSelected = { tab ->
                        when (tab) {
                            0 -> onNavigateHome()
                            1 -> onNavigateControl()
                            2 -> onNavigateAnalytics()
                            3 -> onNavigatePetani()
                        }
                    },
                    onScanClick = onScanClick
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top Bar Navigation
                item {
                    DigitalTwinTopHeader(onBackClick = onBackClick)
                }

                // 2. Live Feed Rendering 3D Card
                item {
                    LiveFeedRenderingCard(
                        controlState = activeControlState,
                        onOpenFullscreen = { isFullscreenOpen = true }
                    )
                }

                // 3. Kendali Ekosistem 2x2 Grid
                item {
                    EcosystemControlSection(
                        controlState = activeControlState,
                        onStateChange = updateControlState
                    )
                }

                // 4. System Health Dark Banner
                item {
                    SystemHealthBannerCard()
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        if (isFullscreenOpen) {
            Interactive3DFullscreenDialog(
                controlState = activeControlState,
                onStateChange = updateControlState,
                onDismiss = { isFullscreenOpen = false }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 1. TOP HEADER SECTION
// ---------------------------------------------------------------------------
@Composable
fun DigitalTwinTopHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = AgriDarkGreenHeader
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                tint = AgriGreenDark,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Digital Twin",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTextDark
            )
        }

        // Profile Avatar Badge
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(AgriTheme.colors.purpleInfoBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                tint = Color(0xFFAB47BC),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 2. LIVE FEED RENDERING 3D CARD WITH SENSOR OVERLAYS
// ---------------------------------------------------------------------------
@Composable
fun LiveFeedRenderingCard(
    controlState: DigitalTwinControlState = DigitalTwinControlState(),
    onOpenFullscreen: (() -> Unit)? = null
) {
    var localFullscreenOpen by remember { mutableStateOf(false) }
    val openViewer = {
        if (onOpenFullscreen != null) onOpenFullscreen() else localFullscreenOpen = true
    }

    if (onOpenFullscreen == null && localFullscreenOpen) {
        Interactive3DFullscreenDialog(
            controlState = controlState,
            onDismiss = { localFullscreenOpen = false }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .clickable { openViewer() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
        ) {
            // 3D Hydroponic Farm Render Image
            Image(
                painter = painterResource(id = R.drawable.img_digital_twin),
                contentDescription = "3D Digital Twin Hydroponic Render",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // --- Sensor Floating Tags Overlaid ---

            // Tag 1: Top Left - Suhu: 24°C
            SensorPillTag(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 40.dp),
                icon = Icons.Default.Thermostat,
                label = "Suhu: 24°C",
                iconTint = AgriGreenDark
            )

            // Tag 2: Middle Right - CO2 & Kelembaban Dual Pill
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp)
                    .offset(y = (20).dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                SensorPillTag(
                    icon = Icons.Outlined.Eco,
                    label = "CO2: 800ppm",
                    iconTint = AgriGreenDark
                )
                SensorPillTag(
                    icon = Icons.Default.WaterDrop,
                    label = "Kelembaban: 65%",
                    iconTint = AgriGreenDark
                )
            }

            // --- Bottom Bar inside Render Image ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Feed Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SMART 3D INTERAKTIF • ${controlState.activeCount}/4 AKTIF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                // Fullscreen Icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { openViewer() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// INTERACTIVE 3D FULLSCREEN OVERLAY (100% OFFLINE SMART 3D THREE.JS VIEWER)
// ---------------------------------------------------------------------------
@Composable
fun Interactive3DFullscreenDialog(
    controlState: DigitalTwinControlState = DigitalTwinControlState(),
    onStateChange: (DigitalTwinControlState) -> Unit = {},
    onDismiss: () -> Unit
) {
    var resetNonce by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1320))
    ) {
        // Real-Time Offline Three.js 3D Viewer synced with ecosystem controls
        Glb3DWebViewer(
            controlState = controlState,
            resetCameraNonce = resetNonce,
            modifier = Modifier.fillMaxSize()
        )

        // Top Control Bar Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }

            // Live Smart 3D Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.65f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SMART 3D DIGITAL TWIN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.4.sp
                    )
                }
            }

            IconButton(
                onClick = { resetNonce++ },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Kamera 3D",
                    tint = Color.White
                )
            }
        }

        // Bottom Controls + Instruction Banner
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Quick IoT toggles synced directly with the 3D scene & main card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FullscreenIotToggleChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.WbSunny,
                        label = "Lampu",
                        active = controlState.growLightOn,
                        activeColor = Color(0xFFE879F9),
                        onClick = { onStateChange(controlState.copy(growLightOn = !controlState.growLightOn)) }
                    )
                    FullscreenIotToggleChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Science,
                        label = "Nutrisi",
                        active = controlState.nutritionOn,
                        activeColor = Color(0xFF4ADE80),
                        onClick = { onStateChange(controlState.copy(nutritionOn = !controlState.nutritionOn)) }
                    )
                    FullscreenIotToggleChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.WaterDrop,
                        label = "Pompa",
                        active = controlState.waterPumpOn,
                        activeColor = Color(0xFF38BDF8),
                        onClick = { onStateChange(controlState.copy(waterPumpOn = !controlState.waterPumpOn)) }
                    )
                    FullscreenIotToggleChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Air,
                        label = "Kipas",
                        active = controlState.fanOn,
                        activeColor = Color(0xFF93C5FD),
                        onClick = { onStateChange(controlState.copy(fanOn = !controlState.fanOn)) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.65f)
            ) {
                Text(
                    text = "Sentuh & Usap untuk putar 360° • Pinch Zoom • 100% Offline",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun FullscreenIotToggleChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (active) activeColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (active) activeColor.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeColor else Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun Glb3DWebViewer(
    controlState: DigitalTwinControlState = DigitalTwinControlState(),
    resetCameraNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSceneReady by remember { mutableStateOf(false) }
    var hasLoadError by remember { mutableStateOf(false) }
    var errorDetail by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.parseColor("#0B1320"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    if (consoleMessage != null) {
                        Log.d(
                            "Glb3DWebViewer",
                            "${consoleMessage.messageLevel()}: ${consoleMessage.message()} (line ${consoleMessage.lineNumber()})"
                        )
                    }
                    return super.onConsoleMessage(consoleMessage)
                }
            }
            onResume()
            resumeTimers()
        }
    }

    DisposableEffect(webView) {
        val jsBridge = AgriViewerJsBridge(
            onLoaded = {
                mainHandler.post {
                    isSceneReady = true
                    isLoading = false
                    hasLoadError = false
                    errorDetail = null
                }
            },
            onError = { message ->
                mainHandler.post {
                    errorDetail = message?.takeIf { it.isNotBlank() }
                        ?: "Model 3D gagal dirender oleh WebGL."
                    isLoading = false
                    hasLoadError = true
                }
            }
        )
        webView.addJavascriptInterface(jsBridge, "AgriBridge")
        onDispose {
            mainHandler.removeCallbacksAndMessages(null)
            webView.stopLoading()
            webView.removeJavascriptInterface("AgriBridge")
            webView.destroy()
        }
    }

    LaunchedEffect(webView, reloadNonce) {
        isLoading = true
        isSceneReady = false
        hasLoadError = false
        errorDetail = null
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url ?: return null
                if (url.host == "appassets.androidplatform.net") {
                    val path = url.path ?: return null
                    if (path == "/favicon.ico") {
                        return WebResourceResponse(
                            "image/x-icon",
                            null,
                            404,
                            "Not Found",
                            emptyMap(),
                            ByteArrayInputStream(ByteArray(0))
                        )
                    }
                    val assetPath = path.removePrefix("/assets/")
                    return runCatching {
                        val mimeType = when {
                            assetPath.endsWith(".html", ignoreCase = true) -> "text/html"
                            assetPath.endsWith(".js", ignoreCase = true) -> "application/javascript"
                            assetPath.endsWith(".css", ignoreCase = true) -> "text/css"
                            else -> "application/octet-stream"
                        }
                        val headers = mapOf(
                            "Access-Control-Allow-Origin" to "*",
                            "Access-Control-Allow-Methods" to "GET, OPTIONS",
                            "Access-Control-Allow-Headers" to "*"
                        )
                        WebResourceResponse(
                            mimeType,
                            "UTF-8",
                            200,
                            "OK",
                            headers,
                            context.assets.open(assetPath)
                        )
                    }.onFailure { err ->
                        Log.e("Glb3DWebViewer", "Failed opening asset: $assetPath", err)
                    }.getOrNull()
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    errorDetail = error?.description?.toString()
                        ?: "Gagal memuat halaman viewer 3D offline."
                    isLoading = false
                    hasLoadError = true
                }
            }
        }
        webView.loadUrl("https://appassets.androidplatform.net/assets/web3d/viewer.html")

        delay(12_000L)
        if (isLoading && !hasLoadError) {
            errorDetail = "Waktu inisialisasi renderer 3D habis. Coba muat ulang."
            isLoading = false
            hasLoadError = true
        }
    }

    LaunchedEffect(webView, isSceneReady, controlState) {
        if (isSceneReady) {
            webView.evaluateJavascript(
                "window.AgriTwin && window.AgriTwin.setIotState({" +
                    "growLightOn:${controlState.growLightOn}," +
                    "nutritionOn:${controlState.nutritionOn}," +
                    "waterPumpOn:${controlState.waterPumpOn}," +
                    "fanOn:${controlState.fanOn}" +
                    "});",
                null
            )
        }
    }

    LaunchedEffect(webView, isSceneReady, resetCameraNonce) {
        if (isSceneReady && resetCameraNonce > 0) {
            webView.evaluateJavascript("window.AgriTwin && window.AgriTwin.resetCamera();", null)
        }
    }

    Box(modifier = modifier) {
        if (!hasLoadError) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { webView }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_digital_twin),
                    contentDescription = "Fallback Preview Digital Twin",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = null,
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Gagal Menampilkan Renderer 3D Interaktif",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = errorDetail
                                ?: "Menampilkan pratinjau statis lahan hidroponik.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { reloadNonce++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Muat Ulang 3D")
                        }
                    }
                }
            }
        }

        if (isLoading && !hasLoadError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B1320).copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = Color(0xFF4ADE80))
                    Text(
                        text = "Memuat Model 3D Hidroponik...",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private class AgriViewerJsBridge(
    private val onLoaded: () -> Unit,
    private val onError: (String?) -> Unit
) {
    @JavascriptInterface
    fun onModelLoaded() {
        onLoaded()
    }

    @JavascriptInterface
    fun onModelError(message: String?) {
        onError(message)
    }
}

@Composable
fun SensorPillTag(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    iconTint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = AgriTheme.colors.surface.copy(alpha = 0.92f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AgriTextDark
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. KENDALI EKOSISTEM 2X2 GRID
// ---------------------------------------------------------------------------
@Composable
fun EcosystemControlSection(
    controlState: DigitalTwinControlState = DigitalTwinControlState(),
    onStateChange: (DigitalTwinControlState) -> Unit = {}
) {
    val activeCount = controlState.activeCount

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kendali Ekosistem",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTextDark
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = AgriGreenMintCard
            ) {
                Text(
                    text = "$activeCount DEVICES ACTIVE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2x2 Controls Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Column 1
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Lampu Grow
                ControlCardItem(
                    title = "LAMPU GROW",
                    value = if (controlState.growLightOn) "14:00 - 22:00" else "OFF",
                    isChecked = controlState.growLightOn,
                    onCheckedChange = { onStateChange(controlState.copy(growLightOn = it)) },
                    icon = Icons.Default.WbSunny,
                    iconBgActive = AgriGreenLight,
                    progressType = if (controlState.growLightOn) 1 else 0
                )

                // Card 3: Nutrisi A/B
                ControlCardItem(
                    title = "NUTRISI A/B",
                    value = if (controlState.nutritionOn) "Dosing 2.4ml/s" else "OFF",
                    isChecked = controlState.nutritionOn,
                    onCheckedChange = { onStateChange(controlState.copy(nutritionOn = it)) },
                    icon = Icons.Default.Science,
                    iconBgActive = AgriGreenLight,
                    progressType = if (controlState.nutritionOn) 2 else 0
                )
            }

            // Column 2
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 2: Pompa Air
                ControlCardItem(
                    title = "POMPA AIR",
                    value = if (controlState.waterPumpOn) "Active • 2.0 L/m" else "OFF",
                    subtext = if (controlState.waterPumpOn) "Flow optimal" else "Next cycle: 18:00",
                    isChecked = controlState.waterPumpOn,
                    onCheckedChange = { onStateChange(controlState.copy(waterPumpOn = it)) },
                    icon = Icons.Default.WaterDrop,
                    iconBgActive = AgriTheme.colors.blueInfoBg,
                    progressType = if (controlState.waterPumpOn) 1 else 0
                )

                // Card 4: Kipas
                ControlCardItem(
                    title = "KIPAS",
                    value = if (controlState.fanOn) "ON • 1200 RPM" else "Standby",
                    subtext = if (controlState.fanOn) "Sirkulasi aktif" else "Trigger at >26°C",
                    isChecked = controlState.fanOn,
                    onCheckedChange = { onStateChange(controlState.copy(fanOn = it)) },
                    icon = Icons.Default.Air,
                    iconBgActive = AgriTheme.colors.grayBgAlt,
                    progressType = if (controlState.fanOn) 1 else 0
                )
            }
        }
    }
}

@Composable
fun ControlCardItem(
    title: String,
    value: String,
    subtext: String? = null,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    iconBgActive: Color,
    progressType: Int // 0: None, 1: Full active bar, 2: Segmented bar
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isChecked) iconBgActive else AgriTheme.colors.grayBgAlt),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isChecked) AgriGreenDark else AgriTheme.colors.grayIcon,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Switch(
                    checked = isChecked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AgriToggleActiveThumb,
                        checkedTrackColor = AgriToggleActiveTrack,
                        uncheckedThumbColor = AgriTheme.colors.surface,
                        uncheckedTrackColor = AgriToggleInactiveTrack
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = AgriGreenDark
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTextDark
            )

            if (subtext != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtext,
                    fontSize = 11.sp,
                    color = AgriTextMuted
                )
            }

            // Progress bar / Indicator line at bottom
            if (progressType == 1) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { 0.65f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = AgriGreenPrimary,
                    trackColor = AgriTheme.colors.grayBorder
                )
            } else if (progressType == 2) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AgriGreenPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AgriGreenPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AgriTheme.colors.grayBorder)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. SYSTEM HEALTH DARK BANNER CARD
// ---------------------------------------------------------------------------
@Composable
fun SystemHealthBannerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AgriDarkSystemHealth)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SYSTEM HEALTH",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenPrimary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "98.4",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "UPTIME",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenPrimary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "124 Hari",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DigitalTwinScreenPreview() {
    MyApplicationTheme {
        DigitalTwinScreen()
    }
}
