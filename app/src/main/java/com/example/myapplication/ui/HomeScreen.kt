package com.example.myapplication.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.myapplication.data.EastJavaCity
import com.example.myapplication.data.EastJavaWeatherCatalog
import com.example.myapplication.data.WeatherSnapshot
import com.example.myapplication.data.WeatherVisualType
import com.example.myapplication.data.WibTimeUtils
import com.example.myapplication.ui.theme.AgriTheme
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.roundToInt

// Design System Colors from Figma Design (theme-aware: follow AgriTheme light/dark)
val AgriBgColor: Color
    @Composable get() = AgriTheme.colors.background
val AgriTextDark: Color
    @Composable get() = AgriTheme.colors.textPrimary
val AgriTextMuted: Color
    @Composable get() = AgriTheme.colors.textSecondary
val AgriGreenPrimary: Color
    @Composable get() = AgriTheme.colors.greenAction
val AgriGreenDark: Color
    @Composable get() = AgriTheme.colors.greenEmphasis
val AgriDarkGreenHeader: Color
    @Composable get() = AgriTheme.colors.greenDeep
val AgriGreenMintCard: Color
    @Composable get() = AgriTheme.colors.mintBg
val AgriGreenLight: Color
    @Composable get() = AgriTheme.colors.greenTintBg
val AgriBlueWater: Color
    @Composable get() = AgriTheme.colors.blueAccent
val AgriOrangeSun: Color
    @Composable get() = AgriTheme.colors.orangeAccent
val AgriBorderLight: Color
    @Composable get() = AgriTheme.colors.border

@Composable
fun AgriSyncHomeScreen(
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToDigitalTwin: () -> Unit = {},
    onNavigateToRecommendation: () -> Unit = {},
    onNavigateToProductionManagement: () -> Unit = {},
    onNavigateToActivityLog: () -> Unit = {},
    onNavigateToControl: () -> Unit = {},
    onNavigateToPetani: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToScan: () -> Unit = {},
    userName: String = "Raditya",
    userRole: String = "Smart Farm Manager",
    selectedCity: EastJavaCity = EastJavaWeatherCatalog.defaultCity,
    weatherSnapshot: WeatherSnapshot? = null,
    isWeatherLoading: Boolean = false,
    weatherError: String? = null,
    onSelectWeatherCity: (EastJavaCity) -> Unit = {},
    onRefreshWeather: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showWeatherDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AgriBgColor,
        bottomBar = {
            AgriSyncBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    when (tab) {
                        1 -> onNavigateToControl()
                        2 -> onNavigateToAnalytics()
                        3 -> onNavigateToPetani()
                    }
                },
                onScanClick = onNavigateToScan
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Header Profile & Weather
            item {
                TopHeaderSection(
                    onNavigateToSettings = onNavigateToSettings,
                    onWeatherClick = { showWeatherDialog = true },
                    userName = userName,
                    userRole = userRole,
                    selectedCity = selectedCity,
                    weatherSnapshot = weatherSnapshot,
                    isWeatherLoading = isWeatherLoading
                )
            }

            // 2. Dampak ECO Banner Card (Green Gradient)
            item {
                EcoImpactBannerCard(onDetailClick = onNavigateToAnalytics)
            }

            // 3. Digital Twin Feature Card
            item {
                DigitalTwinCard(onNavigateToDigitalTwin = onNavigateToDigitalTwin)
            }

            // 4. Manajemen Produksi Feature Card
            item {
                ProductionManagementCard(onClick = onNavigateToProductionManagement)
            }

            // 5. 3 Metrics Grid Row (Suhu Udara, Kelembapan, pH Tanah)
            item {
                ThreeMetricsRow(onMetricClick = onNavigateToAnalytics)
            }

            // 6. Active Plant Card (Selada Rom)
            item {
                ActivePlantCard(onNavigateToAnalytics = onNavigateToAnalytics)
            }

            // 7. Rekomendasi AI Card
            item {
                AiRecommendationCard(onNavigateToRecommendation = onNavigateToRecommendation)
            }

            // 8. Aktivitas Timeline Section
            item {
                RecentActivitiesSection(onSeeAllClick = onNavigateToActivityLog)
            }

            // Bottom Spacing for floating navigation bar
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showWeatherDialog) {
        WeatherDetailAndCityDialog(
            selectedCity = selectedCity,
            weatherSnapshot = weatherSnapshot,
            isWeatherLoading = isWeatherLoading,
            weatherError = weatherError,
            onSelectCity = onSelectWeatherCity,
            onRefresh = onRefreshWeather,
            onNavigateToAnalytics = {
                showWeatherDialog = false
                onNavigateToAnalytics()
            },
            onDismiss = { showWeatherDialog = false }
        )
    }
}

// ---------------------------------------------------------------------------
// 1. TOP HEADER SECTION
// ---------------------------------------------------------------------------
@Composable
fun TopHeaderSection(
    onNavigateToSettings: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    userName: String = "Raditya",
    userRole: String = "Smart Farm Manager",
    selectedCity: EastJavaCity = EastJavaWeatherCatalog.defaultCity,
    weatherSnapshot: WeatherSnapshot? = null,
    isWeatherLoading: Boolean = false
) {
    // Infinite animation transition for continuous micro-interactions
    val infiniteTransition = rememberInfiniteTransition(label = "HeaderAnimations")

    // 1. Weather Sun continuous rotation animation
    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing)
        ),
        label = "SunRotation"
    )

    // 2. Online Dot gentle pulse animation
    val dotScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotPulse"
    )

    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotAlpha"
    )

    val visualType = weatherSnapshot?.visualType ?: WeatherVisualType.CLEAR_DAY
    val (weatherIcon, weatherTint) = weatherVisualSpec(visualType)
    val greetingText = remember { WibTimeUtils.currentWibGreeting() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Side: User Avatar & Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onNavigateToSettings() }
                .padding(vertical = 4.dp, horizontal = 2.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Main Avatar Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AgriTheme.colors.iconBgLight,
                                    AgriGreenPrimary.copy(alpha = 0.15f)
                                )
                            )
                        )
                        .border(1.5.dp, AgriGreenPrimary.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = AgriGreenDark,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Pulsing outer aura ring for online status
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.BottomEnd)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .background(AgriGreenPrimary.copy(alpha = dotAlpha))
                )

                // Solid Online Dot
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(AgriGreenPrimary)
                        .border(2.dp, AgriTheme.colors.surface, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = greetingText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AgriTextMuted,
                    maxLines = 1
                )
                Text(
                    text = userName.ifBlank { "Raditya" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Sleek role badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AgriGreenPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = userRole.ifBlank { "Smart Farm Manager" },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right side: Weather Chip & Settings Icon Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Real-time East Java Weather Chip
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AgriTheme.colors.surface,
                border = BorderStroke(1.dp, AgriGreenPrimary.copy(alpha = 0.15f)),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onWeatherClick() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = "Weather",
                        tint = weatherTint,
                        modifier = Modifier
                            .size(18.dp)
                            .let { mod ->
                                if (visualType == WeatherVisualType.CLEAR_DAY) {
                                    mod.rotate(sunRotation)
                                } else {
                                    mod
                                }
                            }
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = weatherSnapshot?.roundedTempC?.let { "$it°C" } ?: "--°C",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AgriTextDark
                            )
                            Text(
                                text = "•",
                                fontSize = 10.sp,
                                color = AgriTextMuted.copy(alpha = 0.6f)
                            )
                            Text(
                                text = weatherSnapshot?.shortConditionLabel
                                    ?: if (isWeatherLoading) "Memuat" else "Offline",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = AgriTextMuted,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${selectedCity.name}, Jatim",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = AgriTextMuted,
                            maxLines = 1
                        )
                    }
                }
            }

            // Settings Circular Icon Button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AgriTheme.colors.iconBgLight)
                    .clickable { onNavigateToSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = AgriTextDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun weatherVisualSpec(visualType: WeatherVisualType): Pair<ImageVector, Color> =
    when (visualType) {
        WeatherVisualType.CLEAR_DAY -> Icons.Default.WbSunny to AgriOrangeSun
        WeatherVisualType.CLEAR_NIGHT -> Icons.Default.NightsStay to Color(0xFF5C6BC0)
        WeatherVisualType.PARTLY_CLOUDY,
        WeatherVisualType.CLOUDY,
        WeatherVisualType.FOG -> Icons.Default.Cloud to AgriTextMuted
        WeatherVisualType.RAIN -> Icons.Default.WaterDrop to AgriBlueWater
        WeatherVisualType.STORM -> Icons.Default.Thunderstorm to AgriOrangeSun
    }

@Composable
private fun WeatherDetailAndCityDialog(
    selectedCity: EastJavaCity,
    weatherSnapshot: WeatherSnapshot?,
    isWeatherLoading: Boolean,
    weatherError: String?,
    onSelectCity: (EastJavaCity) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onDismiss: () -> Unit
) {
    val visualType = weatherSnapshot?.visualType ?: WeatherVisualType.CLEAR_DAY
    val (weatherIcon, weatherTint) = weatherVisualSpec(visualType)
    val wibDateLabel = remember { WibTimeUtils.currentWibDateLabel() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AgriTheme.colors.surface,
            border = BorderStroke(1.dp, AgriBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cuaca Jawa Timur",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTextDark
                        )
                        Text(
                            text = wibDateLabel,
                            fontSize = 12.sp,
                            color = AgriTextMuted
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isWeatherLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(18.dp),
                                strokeWidth = 2.dp,
                                color = AgriGreenPrimary
                            )
                        } else {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Muat ulang cuaca",
                                    tint = AgriGreenDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = AgriTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Live Weather Summary Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AgriGreenLight.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, AgriGreenPrimary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(AgriTheme.colors.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = weatherIcon,
                                        contentDescription = null,
                                        tint = weatherTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = selectedCity.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AgriTextDark
                                    )
                                    Text(
                                        text = selectedCity.regionNote,
                                        fontSize = 11.sp,
                                        color = AgriTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = weatherSnapshot?.roundedTempC?.let { "$it°C" } ?: "--°C",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AgriTextDark
                                )
                                Text(
                                    text = weatherSnapshot?.conditionLabel
                                        ?: if (isWeatherLoading) "Memuat..." else "Offline",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AgriGreenDark
                                )
                            }
                        }

                        HorizontalDivider(color = AgriBorderLight)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WeatherDialogMetric(
                                label = "Terasa",
                                value = weatherSnapshot?.roundedApparentTempC?.let { "$it°C" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                            WeatherDialogMetric(
                                label = "Lembap",
                                value = weatherSnapshot?.humidityPercent?.let { "$it%" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                            WeatherDialogMetric(
                                label = "Angin",
                                value = weatherSnapshot?.windSpeedKmh?.let { "${it.roundToInt()} km/j" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val footerText = when {
                            weatherError != null -> weatherError
                            weatherSnapshot != null -> {
                                val cacheTag = if (weatherSnapshot.isFromCache) " (Cache)" else ""
                                "Diperbarui ${weatherSnapshot.observedClockWib}$cacheTag • Open-Meteo"
                            }
                            else -> "Menunggu data real-time dari Open-Meteo..."
                        }
                        Text(
                            text = footerText,
                            fontSize = 10.sp,
                            color = if (weatherError != null) AgriOrangeSun else AgriTextMuted
                        )
                    }
                }

                // City Selector Title
                Text(
                    text = "Pilih Lokasi Kebun (Jawa Timur)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriTextDark
                )

                // Scrollable List of East Java Cities
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EastJavaWeatherCatalog.cities.forEach { city ->
                        val isSelected = city.id == selectedCity.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) AgriGreenPrimary.copy(alpha = 0.12f)
                            else AgriTheme.colors.background,
                            border = BorderStroke(
                                width = if (isSelected) 1.2.dp else 1.dp,
                                color = if (isSelected) AgriGreenPrimary else AgriBorderLight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectCity(city) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (isSelected) AgriGreenDark else AgriTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = city.name,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = AgriTextDark
                                        )
                                        Text(
                                            text = city.regionNote,
                                            fontSize = 10.sp,
                                            color = AgriTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = AgriGreenPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onNavigateToAnalytics) {
                        Text(
                            text = "Buka Analitik",
                            fontWeight = FontWeight.SemiBold,
                            color = AgriGreenDark
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AgriGreenPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Tutup",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherDialogMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AgriTextDark
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = AgriTextMuted
        )
    }
}

// ---------------------------------------------------------------------------
// 2. DAMPAK ECO BANNER CARD
// ---------------------------------------------------------------------------
@Composable
fun EcoImpactBannerCard(
    onDetailClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF158340),
                            Color(0xFF28C265)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                // Eco Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Eco,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "DAMPAK ECO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stat Big Number
                Text(
                    text = "1.5 kg",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "CO2 Dihemat Hari Ini",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Lihat Detail Link
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onDetailClick() }
                ) {
                    Text(
                        text = "Lihat Detail",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. DIGITAL TWIN CARD
// ---------------------------------------------------------------------------
@Composable
fun DigitalTwinCard(onNavigateToDigitalTwin: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToDigitalTwin() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AgriGreenMintCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AgriTheme.colors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = AgriGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        // Status Indicator Dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AgriGreenPrimary)
                                .align(Alignment.TopEnd)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Digital Twin",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriTextDark
                    )
                    Text(
                        text = "Lihat visualisasi 3D pertanian Anda",
                        fontSize = 12.sp,
                        color = AgriTextMuted
                    )
                }
            }

            // Circle Arrow Button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AgriTheme.colors.surface)
                    .clickable { onNavigateToDigitalTwin() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AgriGreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. MANAJEMEN PRODUKSI CARD
// ---------------------------------------------------------------------------
@Composable
fun ProductionManagementCard(
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AgriGreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFlorist,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Manajemen Produksi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriTextDark
                    )
                    Text(
                        text = "Kelola Jadwal & Bibit Tanaman",
                        fontSize = 12.sp,
                        color = AgriTextMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AgriBgColor)
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AgriTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. THREE METRICS ROW (Suhu Udara, Kelembapan, pH Tanah)
// ---------------------------------------------------------------------------
@Composable
fun ThreeMetricsRow(
    onMetricClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetricBoxItem(
            modifier = Modifier.weight(1f),
            title = "SUHU UDARA",
            value = "24°C",
            icon = Icons.Default.Thermostat,
            iconBgColor = AgriGreenLight,
            iconTint = AgriGreenPrimary,
            onClick = onMetricClick
        )
        MetricBoxItem(
            modifier = Modifier.weight(1f),
            title = "KELEMBAPAN",
            value = "65%",
            icon = Icons.Default.WaterDrop,
            iconBgColor = AgriTheme.colors.blueInfoBg,
            iconTint = AgriBlueWater,
            onClick = onMetricClick
        )
        MetricBoxItem(
            modifier = Modifier.weight(1f),
            title = "PH TANAH",
            value = "6.5",
            icon = Icons.Outlined.LocalFlorist,
            iconBgColor = AgriGreenLight,
            iconTint = AgriGreenPrimary,
            onClick = onMetricClick
        )
    }
}

@Composable
fun MetricBoxItem(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTextDark
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = AgriTextMuted
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 6. ACTIVE PLANT CARD (Selada Rom)
// ---------------------------------------------------------------------------
@Composable
fun ActivePlantCard(onNavigateToAnalytics: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AgriGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalFlorist,
                            contentDescription = "Selada Rom",
                            tint = AgriGreenDark,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Selada Romaine",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTextDark
                        )
                        Text(
                            text = "TANAMAN AKTIF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AgriGreenLight
                ) {
                    Text(
                        text = "Hari 18 dari 30",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Step Progress Bar (Semai -> Vegetatif -> Panen)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Semai",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark
                    )
                    Text(
                        text = "Vegetatif",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark
                    )
                    Text(
                        text = "Panen",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = AgriTheme.colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(AgriGreenDark)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(AgriGreenDark)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(AgriTheme.colors.grayBorder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3 Sub Metric Chips (HUM, PH, SUHU)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlantSubMetric(
                    modifier = Modifier.weight(1f),
                    value = "62%",
                    label = "HUM",
                    icon = Icons.Default.WaterDrop,
                    iconTint = AgriBlueWater
                )
                PlantSubMetric(
                    modifier = Modifier.weight(1f),
                    value = "6.0",
                    label = "PH",
                    icon = Icons.Outlined.LocalFlorist,
                    iconTint = AgriGreenPrimary
                )
                PlantSubMetric(
                    modifier = Modifier.weight(1f),
                    value = "23°C",
                    label = "SUHU",
                    icon = Icons.Default.Thermostat,
                    iconTint = AgriOrangeSun
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Link Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToAnalytics() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lihat Analitik Detail",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AgriGreenDark,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun PlantSubMetric(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    iconTint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AgriBgColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AgriTextDark
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = AgriTextMuted
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. REKOMENDASI AI CARD
// ---------------------------------------------------------------------------
@Composable
fun AiRecommendationCard(
    onNavigateToRecommendation: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToRecommendation() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AgriGreenMintCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AgriTheme.colors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AgriGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Rekomendasi AI",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriTextDark
                    )
                    Text(
                        text = "Optimalkan panen kamu",
                        fontSize = 11.sp,
                        color = AgriTextMuted
                    )
                }
            }

            Button(
                onClick = onNavigateToRecommendation,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AgriTheme.colors.surface,
                    contentColor = AgriTextDark
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Cek Rekomendasi",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. RECENT ACTIVITIES TIMELINE SECTION
// ---------------------------------------------------------------------------
@Composable
fun RecentActivitiesSection(
    onSeeAllClick: () -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Aktivitas",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgriTextDark
            )
            Text(
                text = "Lihat Semua",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AgriGreenDark,
                modifier = Modifier.clickable { onSeeAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSeeAllClick() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Item 1: Level air
                Row(verticalAlignment = Alignment.Top) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AgriTheme.colors.blueInfoBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = AgriBlueWater,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(28.dp)
                                .background(AgriBorderLight)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Sistem memeriksa level air",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTextDark
                        )
                        Text(
                            text = "10m yang lalu",
                            fontSize = 11.sp,
                            color = AgriTextMuted
                        )
                    }
                }

                // Item 2: Mode Siang
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AgriTheme.colors.yellowWarnBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = AgriOrangeSun,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Pencahayaan beralih ke Mode Siang",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTextDark
                        )
                        Text(
                            text = "2j yang lalu",
                            fontSize = 11.sp,
                            color = AgriTextMuted
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 9. BOTTOM NAVIGATION BAR WITH ELEVATED CENTER SCAN BUTTON
// ---------------------------------------------------------------------------
@Composable
fun AgriSyncBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onScanClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AgriTheme.colors.surface,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(68.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Item 1: Beranda
                BottomNavItem(
                    label = "Home",
                    icon = Icons.Default.GridView,
                    isSelected = selectedTab == 0,
                    onClick = { onTabSelected(0) }
                )

                // Item 2: Controls
                BottomNavItem(
                    label = "Controls",
                    icon = Icons.Default.Tune,
                    isSelected = selectedTab == 1,
                    onClick = { onTabSelected(1) }
                )

                // Item 3: Center FAB Placeholder
                Spacer(modifier = Modifier.width(48.dp))

                // Item 4: Analytics
                BottomNavItem(
                    label = "Analytics",
                    icon = Icons.Default.BarChart,
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) }
                )

                // Item 5: Petani
                BottomNavItem(
                    label = "Petani",
                    icon = Icons.Default.Person,
                    isSelected = selectedTab == 3,
                    onClick = { onTabSelected(3) }
                )
            }
        }

        // Center Floating Elevated Green Scan Button
        FloatingActionButton(
            onClick = { onScanClick() },
            modifier = Modifier
                .navigationBarsPadding()
                .offset(y = (-20).dp)
                .size(56.dp),
            shape = CircleShape,
            containerColor = Color(0xFF2F7F33),
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Scan QR",
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) AgriTheme.colors.primary else AgriTheme.colors.textMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) AgriTheme.colors.primary else AgriTheme.colors.textMuted
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AgriSyncHomeScreenFigmaPreview() {
    MyApplicationTheme {
        AgriSyncHomeScreen()
    }
}
