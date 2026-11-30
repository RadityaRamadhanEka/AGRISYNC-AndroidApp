package com.example.myapplication.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.EastJavaCity
import com.example.myapplication.data.EastJavaWeatherCatalog
import com.example.myapplication.data.WeatherSnapshot
import com.example.myapplication.data.WeatherVisualType
import com.example.myapplication.data.WibTimeUtils
import com.example.myapplication.ui.theme.AgriTheme
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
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
private fun Modifier.bounceClick(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BounceClickScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

@Composable
private fun AnimatedDashboardSection(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 40L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 320)) +
            slideInVertically(
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 7 }
            )
    ) {
        content()
    }
}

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
    var showWeatherSheet by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header Profile & Weather
            item {
                AnimatedDashboardSection(index = 0) {
                    TopHeaderSection(
                        onNavigateToSettings = onNavigateToSettings,
                        onWeatherClick = { showWeatherSheet = true },
                        userName = userName,
                        userRole = userRole,
                        selectedCity = selectedCity,
                        weatherSnapshot = weatherSnapshot,
                        isWeatherLoading = isWeatherLoading
                    )
                }
            }

            // 2. Dampak ECO Banner Card (Green Gradient)
            item {
                AnimatedDashboardSection(index = 1) {
                    EcoImpactBannerCard(onDetailClick = onNavigateToAnalytics)
                }
            }

            // 3. Digital Twin Feature Card
            item {
                AnimatedDashboardSection(index = 2) {
                    DigitalTwinCard(onNavigateToDigitalTwin = onNavigateToDigitalTwin)
                }
            }

            // 4. Manajemen Produksi Feature Card
            item {
                AnimatedDashboardSection(index = 3) {
                    ProductionManagementCard(onClick = onNavigateToProductionManagement)
                }
            }

            // 5. 3 Metrics Grid Row (Suhu Sensor, Kelembapan, pH Tanah)
            item {
                AnimatedDashboardSection(index = 4) {
                    ThreeMetricsRow(onMetricClick = onNavigateToAnalytics)
                }
            }

            // 6. Active Plant Card (Selada Rom)
            item {
                AnimatedDashboardSection(index = 5) {
                    ActivePlantCard(onNavigateToAnalytics = onNavigateToAnalytics)
                }
            }

            // 7. Rekomendasi AI Card
            item {
                AnimatedDashboardSection(index = 6) {
                    AiRecommendationCard(onNavigateToRecommendation = onNavigateToRecommendation)
                }
            }

            // 8. Aktivitas Timeline Section
            item {
                AnimatedDashboardSection(index = 7) {
                    RecentActivitiesSection(onSeeAllClick = onNavigateToActivityLog)
                }
            }

            // Bottom Spacing for floating navigation bar
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showWeatherSheet) {
        WeatherDetailBottomSheet(
            selectedCity = selectedCity,
            weatherSnapshot = weatherSnapshot,
            isWeatherLoading = isWeatherLoading,
            weatherError = weatherError,
            onSelectCity = onSelectWeatherCity,
            onRefresh = onRefreshWeather,
            onNavigateToAnalytics = {
                showWeatherSheet = false
                onNavigateToAnalytics()
            },
            onDismiss = { showWeatherSheet = false }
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
    val infiniteTransition = rememberInfiniteTransition(label = "HeaderAnimations")

    // Online Dot gentle pulse animation
    val dotScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotPulse"
    )

    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotAlpha"
    )

    val visualType = weatherSnapshot?.visualType ?: WeatherVisualType.CLEAR_DAY
    val (_, weatherTint) = weatherVisualSpec(visualType)
    val animatedWeatherAccent by animateColorAsState(
        targetValue = weatherTint,
        animationSpec = tween(450),
        label = "WeatherChipAccent"
    )
    val greetingText = remember { WibTimeUtils.currentWibGreeting() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Side: User Avatar & Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .bounceClick { onNavigateToSettings() }
                .padding(vertical = 4.dp, horizontal = 2.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AgriTheme.colors.iconBgLight,
                                    AgriGreenPrimary.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .border(1.5.dp, AgriGreenPrimary.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = AgriGreenDark,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.BottomEnd)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .background(AgriGreenPrimary.copy(alpha = dotAlpha))
                )

                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(AgriGreenPrimary)
                        .border(2.dp, AgriTheme.colors.surface, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = greetingText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AgriTextMuted,
                    maxLines = 1
                )
                Text(
                    text = userName.ifBlank { "Raditya" },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AgriGreenPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.padding(top = 1.dp)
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

        // Right side: Animated Weather Pill & Settings Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AgriTheme.colors.surface,
                border = BorderStroke(1.dp, animatedWeatherAccent.copy(alpha = 0.28f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .bounceClick { onWeatherClick() }
            ) {
                Row(
                    modifier = Modifier.padding(start = 7.dp, end = 9.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(animatedWeatherAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedWeatherIcon(
                            visualType = visualType,
                            iconSize = 17.dp
                        )
                    }

                    AnimatedContent(
                        targetState = Triple(
                            weatherSnapshot?.roundedTempC,
                            weatherSnapshot?.shortConditionLabel,
                            selectedCity.name
                        ),
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 3 })
                        },
                        label = "WeatherChipText"
                    ) { (tempC, shortLabel, cityName) ->
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tempC?.let { "$it°C" } ?: "--°C",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AgriTextDark
                                )
                                Text(
                                    text = "•",
                                    fontSize = 10.sp,
                                    color = AgriTextMuted.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = shortLabel ?: if (isWeatherLoading) "Memuat" else "Offline",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AgriTextMuted,
                                    maxLines = 1
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$cityName, Jatim",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AgriTextMuted,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Ganti kota",
                                    tint = AgriTextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Settings Circular Icon Button
            Surface(
                shape = CircleShape,
                color = AgriTheme.colors.surface,
                border = BorderStroke(1.dp, AgriBorderLight),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .bounceClick { onNavigateToSettings() }
            ) {
                Box(contentAlignment = Alignment.Center) {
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
}

@Composable
private fun AnimatedWeatherIcon(
    visualType: WeatherVisualType,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    val (icon, tint) = weatherVisualSpec(visualType)
    val transition = rememberInfiniteTransition(label = "WeatherIconAnim")

    val sunRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(16000, easing = LinearEasing)),
        label = "SunRotate"
    )
    val sunBreath by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SunBreath"
    )
    val moonTilt by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MoonTilt"
    )
    val cloudFloat by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CloudFloat"
    )
    val rainBob by transition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "RainBob"
    )
    val stormPulse by transition.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StormPulse"
    )

    val animModifier = when (visualType) {
        WeatherVisualType.CLEAR_DAY -> modifier
            .rotate(sunRotation)
            .scale(sunBreath)
        WeatherVisualType.CLEAR_NIGHT -> modifier.rotate(moonTilt)
        WeatherVisualType.PARTLY_CLOUDY,
        WeatherVisualType.CLOUDY,
        WeatherVisualType.FOG -> modifier.graphicsLayer { translationX = cloudFloat }
        WeatherVisualType.RAIN -> modifier.graphicsLayer { translationY = rainBob }
        WeatherVisualType.STORM -> modifier.scale(stormPulse)
    }

    Icon(
        imageVector = icon,
        contentDescription = "Weather Icon",
        tint = tint,
        modifier = animModifier.size(iconSize)
    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherDetailBottomSheet(
    selectedCity: EastJavaCity,
    weatherSnapshot: WeatherSnapshot?,
    isWeatherLoading: Boolean,
    weatherError: String?,
    onSelectCity: (EastJavaCity) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visualType = weatherSnapshot?.visualType ?: WeatherVisualType.CLEAR_DAY
    val (_, weatherTint) = weatherVisualSpec(visualType)
    val animatedTint by animateColorAsState(
        targetValue = weatherTint,
        animationSpec = tween(400),
        label = "SheetWeatherTint"
    )
    val wibDateLabel = remember { WibTimeUtils.currentWibDateLabel() }

    val refreshTransition = rememberInfiniteTransition(label = "RefreshSpin")
    val refreshSpin by refreshTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing)),
        label = "SpinAngle"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AgriTheme.colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgriTextDark
                    )
                    Text(
                        text = wibDateLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AgriTextMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AgriTheme.colors.background,
                        border = BorderStroke(1.dp, AgriBorderLight),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isWeatherLoading) { onRefresh() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang cuaca",
                                tint = AgriGreenDark,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(if (isWeatherLoading) refreshSpin else 0f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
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

            // Live Weather Hero Card with subtle gradient
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, animatedTint.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    animatedTint.copy(alpha = 0.14f),
                                    AgriGreenLight.copy(alpha = 0.55f)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(AgriTheme.colors.surface)
                                        .border(1.dp, animatedTint.copy(alpha = 0.25f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedWeatherIcon(
                                        visualType = visualType,
                                        iconSize = 30.dp
                                    )
                                }

                                AnimatedContent(
                                    targetState = selectedCity,
                                    transitionSpec = {
                                        fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                                    },
                                    label = "SheetCityHeader"
                                ) { city ->
                                    Column {
                                        Text(
                                            text = city.name,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AgriTextDark
                                        )
                                        Text(
                                            text = city.regionNote,
                                            fontSize = 11.sp,
                                            color = AgriTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = weatherSnapshot?.roundedTempC to weatherSnapshot?.conditionLabel,
                                transitionSpec = {
                                    (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 4 }) togetherWith
                                        (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 4 })
                                },
                                label = "SheetTemp"
                            ) { (tempC, condition) ->
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = tempC?.let { "$it°C" } ?: "--°C",
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AgriTextDark
                                    )
                                    Text(
                                        text = condition ?: if (isWeatherLoading) "Memuat..." else "Offline",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AgriGreenDark
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = AgriBorderLight.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeatherDialogMetric(
                                label = "Terasa",
                                value = weatherSnapshot?.roundedApparentTempC?.let { "$it°C" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                            WeatherDialogMetric(
                                label = "Kelembapan",
                                value = weatherSnapshot?.humidityPercent?.let { "$it%" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                            WeatherDialogMetric(
                                label = "Angin",
                                value = weatherSnapshot?.windSpeedKmh?.let { "${it.roundToInt()} km/j" } ?: "--",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val statusText = when {
                            weatherError != null -> weatherError
                            weatherSnapshot != null -> {
                                val prefix = if (weatherSnapshot.isFromCache) "Data tersimpan" else "Pembaruan langsung"
                                "$prefix • ${weatherSnapshot.observedClockWib}"
                            }
                            else -> "Menunggu pembaruan cuaca..."
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (weatherError != null) AgriOrangeSun else AgriGreenPrimary)
                            )
                            Text(
                                text = statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (weatherError != null) AgriOrangeSun else AgriTextMuted
                            )
                        }
                    }
                }
            }

            // City Selector Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilih Lokasi Kebun",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriTextDark
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AgriGreenLight
                ) {
                    Text(
                        text = "Jawa Timur",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 2-Column Compact Animated City Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EastJavaWeatherCatalog.cities.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { city ->
                            EastJavaCityGridTile(
                                city = city,
                                isSelected = city.id == selectedCity.id,
                                onClick = { onSelectCity(city) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onNavigateToAnalytics,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AgriGreenPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Buka Analitik",
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark
                    )
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AgriGreenPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Selesai",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EastJavaCityGridTile(
    city: EastJavaCity,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AgriGreenPrimary.copy(alpha = 0.14f) else AgriTheme.colors.background,
        animationSpec = tween(240),
        label = "CityTileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) AgriGreenPrimary else AgriBorderLight,
        animationSpec = tween(240),
        label = "CityTileBorder"
    )
    val tileScale by animateFloatAsState(
        targetValue = if (isSelected) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "CityTileScale"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 1.4.dp else 1.dp, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .clip(RoundedCornerShape(14.dp))
            .bounceClick { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isSelected) AgriGreenDark else AgriTextMuted,
                    modifier = Modifier.size(15.dp)
                )
                Column {
                    Text(
                        text = city.name,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = AgriTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = city.regionNote,
                        fontSize = 9.5.sp,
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
                    modifier = Modifier.size(16.dp)
                )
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = AgriTheme.colors.surface.copy(alpha = 0.78f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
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
}

// ---------------------------------------------------------------------------
// 2. DAMPAK ECO BANNER CARD
// ---------------------------------------------------------------------------
@Composable
fun EcoImpactBannerCard(
    onDetailClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .bounceClick { onDetailClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF158340),
                            Color(0xFF28C265)
                        )
                    )
                )
        ) {
            // Subtle decorative ambient circles
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 34.dp, y = (-32).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-16).dp, y = 26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
            )

            Column(modifier = Modifier.padding(20.dp)) {
                // Eco Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f)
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
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "CO2 Dihemat Hari Ini",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Lihat Detail Link Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Lihat Detail",
                            fontSize = 12.sp,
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
}

// ---------------------------------------------------------------------------
// 3. DIGITAL TWIN CARD
// ---------------------------------------------------------------------------
@Composable
fun DigitalTwinCard(onNavigateToDigitalTwin: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .bounceClick { onNavigateToDigitalTwin() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriGreenMintCard),
        border = BorderStroke(1.dp, AgriGreenPrimary.copy(alpha = 0.16f))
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
                        .clip(RoundedCornerShape(14.dp))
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
                        color = AgriTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AgriTheme.colors.surface),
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
            .clip(RoundedCornerShape(22.dp))
            .bounceClick { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        border = BorderStroke(1.dp, AgriBorderLight.copy(alpha = 0.7f)),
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
                        .clip(RoundedCornerShape(14.dp))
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
                        color = AgriTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AgriBgColor),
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
// 5. THREE METRICS ROW (Suhu Sensor, Kelembapan, pH Tanah)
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
            title = "SUHU SENSOR",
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
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .bounceClick { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        border = BorderStroke(1.dp, AgriBorderLight.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp, horizontal = 8.dp),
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
                color = AgriTextMuted,
                maxLines = 1
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 6. ACTIVE PLANT CARD (Selada Rom)
// ---------------------------------------------------------------------------
@Composable
fun ActivePlantCard(onNavigateToAnalytics: () -> Unit = {}) {
    var progressAnimated by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        progressAnimated = true
    }
    val stageFill by animateFloatAsState(
        targetValue = if (progressAnimated) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "PlantStageFill"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
        border = BorderStroke(1.dp, AgriBorderLight.copy(alpha = 0.7f)),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AgriGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalFlorist,
                            contentDescription = "Selada Rom",
                            tint = AgriGreenDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Selada Romaine",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "TANAMAN AKTIF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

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

            Spacer(modifier = Modifier.height(18.dp))

            // Animated Step Progress Bar (Semai -> Vegetatif -> Panen)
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
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AgriTheme.colors.grayBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stageFill)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(AgriGreenDark)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AgriTheme.colors.grayBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stageFill)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(AgriGreenPrimary)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AgriTheme.colors.grayBorder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Link Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .bounceClick { onNavigateToAnalytics() }
                    .padding(vertical = 6.dp),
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
        shape = RoundedCornerShape(16.dp),
        color = AgriBgColor,
        border = BorderStroke(1.dp, AgriBorderLight.copy(alpha = 0.55f))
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
            .clip(RoundedCornerShape(22.dp))
            .bounceClick { onNavigateToRecommendation() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AgriGreenMintCard),
        border = BorderStroke(1.dp, AgriGreenPrimary.copy(alpha = 0.16f))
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
                        color = AgriTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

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
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSeeAllClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .bounceClick { onSeeAllClick() },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = AgriTheme.colors.surface),
            border = BorderStroke(1.dp, AgriBorderLight.copy(alpha = 0.7f)),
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
