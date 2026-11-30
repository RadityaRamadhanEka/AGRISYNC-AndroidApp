package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.data.AgriSyncPreferences
import com.example.myapplication.data.EastJavaWeatherCatalog
import com.example.myapplication.data.EastJavaWeatherRepository
import kotlinx.coroutines.delay
import com.example.myapplication.ui.ActivityLogScreen
import com.example.myapplication.ui.AgriSyncHomeScreen
import com.example.myapplication.ui.AiRecommendationScreen
import com.example.myapplication.ui.AnalyticsDetailScreen
import com.example.myapplication.ui.BreakEvenSimulatorScreen
import com.example.myapplication.ui.DeviceConnectivityScreen
import com.example.myapplication.ui.DigitalTwinScreen
import com.example.myapplication.ui.EditProfileScreen
import com.example.myapplication.ui.EnergyOverviewScreen
import com.example.myapplication.ui.FarmerFeatureScreen
import com.example.myapplication.ui.FeasibilityAnalysisScreen
import com.example.myapplication.ui.IotControlCenterScreen
import com.example.myapplication.ui.LoginScreen
import com.example.myapplication.ui.NotificationPreferencesScreen
import com.example.myapplication.ui.OnboardingScreen
import com.example.myapplication.ui.PlantScanScreen
import com.example.myapplication.ui.ProductionManagementScreen
import com.example.myapplication.ui.RegisterScreen
import com.example.myapplication.ui.SettingsScreen
import com.example.myapplication.ui.SplashScreen
import com.example.myapplication.ui.WelcomeScreen
import com.example.myapplication.ui.theme.AgriTheme
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { AgriSyncPreferences(applicationContext) }
            var isDarkMode by rememberSaveable { mutableStateOf(prefs.isDarkMode) }
            var userProfile by remember { mutableStateOf(prefs.getUserProfile()) }
            var notificationSettings by remember { mutableStateOf(prefs.getNotificationSettings()) }
            var isIotAutoMode by rememberSaveable { mutableStateOf(prefs.isIotAutoMode) }
            var customDevices by remember { mutableStateOf(prefs.getCustomDeviceSerials()) }
            var digitalTwinControls by remember { mutableStateOf(prefs.getDigitalTwinControls()) }
            var selectedWeatherCity by remember {
                mutableStateOf(EastJavaWeatherCatalog.findById(prefs.selectedWeatherCityId))
            }
            var weatherSnapshot by remember {
                mutableStateOf(prefs.getCachedWeather(selectedWeatherCity.id))
            }
            var isWeatherLoading by remember { mutableStateOf(false) }
            var weatherError by remember { mutableStateOf<String?>(null) }
            var weatherRefreshNonce by remember { mutableIntStateOf(0) }
            var backStack by rememberSaveable { mutableStateOf(intArrayOf(10)) }
            var showWelcomeHelpDialog by remember { mutableStateOf(false) }

            val currentScreen = backStack.lastOrNull() ?: 0

            fun navigateTo(screen: Int) {
                if (backStack.lastOrNull() != screen) {
                    backStack = backStack + screen
                }
            }

            fun navigateRootTab(tabScreen: Int) {
                backStack = if (tabScreen == 0) intArrayOf(0) else intArrayOf(0, tabScreen)
            }

            fun popBack(fallback: Int = 0) {
                backStack = if (backStack.size > 1) {
                    backStack.dropLast(1).toIntArray()
                } else {
                    intArrayOf(fallback)
                }
            }

            fun completeAuth() {
                prefs.isLoggedIn = true
                backStack = intArrayOf(0)
            }

            fun signOut() {
                prefs.clearSession()
                backStack = intArrayOf(12)
            }

            BackHandler(enabled = backStack.size > 1) {
                popBack()
            }

            // Keep system bar icons legible when the in-app theme switches
            LaunchedEffect(isDarkMode) {
                val transparent = Color.Transparent.toArgb()
                val style = if (isDarkMode) SystemBarStyle.dark(transparent)
                else SystemBarStyle.light(transparent, transparent)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            // Fetch real-time East Java weather and refresh every 15 minutes while active
            LaunchedEffect(selectedWeatherCity.id, weatherRefreshNonce) {
                while (true) {
                    isWeatherLoading = true
                    try {
                        val result = EastJavaWeatherRepository.fetchCurrentWeather(selectedWeatherCity)
                        result.onSuccess { snapshot ->
                            weatherSnapshot = snapshot
                            weatherError = null
                            prefs.saveCachedWeather(snapshot)
                        }.onFailure {
                            weatherError = if (weatherSnapshot != null) {
                                "Mode offline • menampilkan data terakhir"
                            } else {
                                "Gagal memuat cuaca • cek koneksi internet"
                            }
                        }
                    } finally {
                        isWeatherLoading = false
                    }
                    delay(15 * 60 * 1000L)
                }
            }

            MyApplicationTheme(darkTheme = isDarkMode, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AgriTheme.colors.background
                ) {
                    when (currentScreen) {
                        10 -> SplashScreen(
                            onSplashFinished = {
                                backStack = if (prefs.isLoggedIn) intArrayOf(0) else intArrayOf(11)
                            }
                        )
                        11 -> OnboardingScreen(
                            onOnboardingFinished = { navigateTo(12) },
                            onSkip = { navigateTo(12) },
                            onLoginClick = { backStack = intArrayOf(12, 13) }
                        )
                        12 -> WelcomeScreen(
                            onGetStarted = { navigateTo(14) },
                            onLogin = { navigateTo(13) },
                            onHelpClick = { showWelcomeHelpDialog = true }
                        )
                        13 -> LoginScreen(
                            onAuthSuccess = { completeAuth() },
                            onAuthenticated = { name, email ->
                                prefs.saveAuthenticatedUser(name, email)
                                userProfile = prefs.getUserProfile()
                            },
                            onNavigateToRegister = { backStack = intArrayOf(12, 14) },
                            onBackClick = { popBack(fallback = 12) }
                        )
                        14 -> RegisterScreen(
                            onAuthSuccess = { completeAuth() },
                            onAuthenticated = { name, email ->
                                prefs.saveAuthenticatedUser(name, email)
                                userProfile = prefs.getUserProfile()
                            },
                            onNavigateToLogin = { backStack = intArrayOf(12, 13) },
                            onBackClick = { popBack(fallback = 12) }
                        )
                        0 -> AgriSyncHomeScreen(
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToDigitalTwin = { navigateTo(2) },
                            onNavigateToRecommendation = { navigateTo(3) },
                            onNavigateToProductionManagement = { navigateTo(4) },
                            onNavigateToActivityLog = { navigateTo(7) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onNavigateToSettings = { navigateTo(16) },
                            onNavigateToScan = { navigateTo(20) },
                            userName = userProfile.fullName,
                            userRole = userProfile.farmRole,
                            selectedCity = selectedWeatherCity,
                            weatherSnapshot = weatherSnapshot,
                            isWeatherLoading = isWeatherLoading,
                            weatherError = weatherError,
                            onSelectWeatherCity = { city ->
                                prefs.selectedWeatherCityId = city.id
                                weatherSnapshot = prefs.getCachedWeather(city.id)
                                weatherError = null
                                selectedWeatherCity = city
                            },
                            onRefreshWeather = {
                                weatherRefreshNonce++
                            }
                        )
                        1 -> AnalyticsDetailScreen(
                            onBackClick = { popBack() },
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToProductionManagement = { navigateTo(4) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        2 -> DigitalTwinScreen(
                            onBackClick = { popBack() },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) },
                            controlState = digitalTwinControls,
                            onControlStateChange = { updated ->
                                digitalTwinControls = updated
                                prefs.saveDigitalTwinControls(updated)
                            }
                        )
                        3 -> AiRecommendationScreen(
                            onBackClick = { popBack() },
                            onSelectPlant = { plant ->
                                Toast.makeText(
                                    this@MainActivity,
                                    "${plant.name} dipilih untuk jadwal tanam",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateTo(4)
                            },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        4 -> ProductionManagementScreen(
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToDigitalTwin = { navigateTo(2) },
                            onNavigateToRecommendation = { navigateTo(3) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onNavigateToSettings = { navigateTo(16) },
                            onNavigateToFeasibility = { navigateTo(5) },
                            onNavigateToBEPSimulator = { navigateTo(6) },
                            onScanClick = { navigateTo(20) }
                        )
                        5 -> FeasibilityAnalysisScreen(
                            onBackClick = { popBack(fallback = 4) },
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToProductionManagement = { popBack(fallback = 4) },
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onNavigateToSettings = { navigateTo(16) },
                            onScanClick = { navigateTo(20) }
                        )
                        6 -> BreakEvenSimulatorScreen(
                            onBackClick = { popBack(fallback = 4) },
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToProductionManagement = { popBack(fallback = 4) },
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onNavigateToSettings = { navigateTo(16) },
                            onScanClick = { navigateTo(20) }
                        )
                        7 -> ActivityLogScreen(
                            onBackClick = { popBack() },
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToDigitalTwin = { navigateTo(2) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToPetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        8 -> IotControlCenterScreen(
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateAnalitik = { navigateRootTab(1) },
                            onNavigateEnergy = { navigateTo(9) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) },
                            initialAutoMode = isIotAutoMode,
                            onAutoModeChanged = { enabled ->
                                isIotAutoMode = enabled
                                prefs.isIotAutoMode = enabled
                            }
                        )
                        9 -> EnergyOverviewScreen(
                            onBackClick = { popBack(fallback = 8) },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalitik = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        15 -> FarmerFeatureScreen(
                            onNavigateToHome = { navigateRootTab(0) },
                            onNavigateToControl = { navigateRootTab(8) },
                            onNavigateToAnalytics = { navigateRootTab(1) },
                            onNavigateToScan = { navigateTo(20) }
                        )
                        16 -> SettingsScreen(
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { enabled ->
                                isDarkMode = enabled
                                prefs.isDarkMode = enabled
                            },
                            userName = userProfile.fullName,
                            userRole = userProfile.farmRole,
                            onNavigateToEditProfile = { navigateTo(17) },
                            onNavigateToDeviceConnectivity = { navigateTo(18) },
                            onNavigateToNotificationPreferences = { navigateTo(19) },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) },
                            onSignOut = { signOut() }
                        )
                        17 -> EditProfileScreen(
                            initialProfile = userProfile,
                            onSaveProfile = { updated ->
                                prefs.saveUserProfile(updated)
                                userProfile = prefs.getUserProfile()
                            },
                            onBackClick = { popBack(fallback = 16) },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        18 -> DeviceConnectivityScreen(
                            customDevices = customDevices,
                            onAddDevice = { serial ->
                                customDevices = prefs.addCustomDeviceSerial(serial)
                            },
                            onBackClick = { popBack(fallback = 16) },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        19 -> NotificationPreferencesScreen(
                            initialSettings = notificationSettings,
                            onSettingsChanged = { updated ->
                                notificationSettings = updated
                                prefs.saveNotificationSettings(updated)
                            },
                            onBackClick = { popBack(fallback = 16) },
                            onNavigateHome = { navigateRootTab(0) },
                            onNavigateControl = { navigateRootTab(8) },
                            onNavigateAnalytics = { navigateRootTab(1) },
                            onNavigatePetani = { navigateRootTab(15) },
                            onScanClick = { navigateTo(20) }
                        )
                        20 -> PlantScanScreen(
                            onBackClick = { popBack(fallback = 0) },
                            onNavigateToRecommendation = { navigateTo(3) }
                        )
                    }

                    if (showWelcomeHelpDialog) {
                        AlertDialog(
                            onDismissRequest = { showWelcomeHelpDialog = false },
                            containerColor = AgriTheme.colors.surface,
                            title = {
                                Text(
                                    text = "Pusat Bantuan AgriSync",
                                    fontWeight = FontWeight.Bold,
                                    color = AgriTheme.colors.textPrimary
                                )
                            },
                            text = {
                                Text(
                                    text = "Silakan tekan \"DAFTAR SEKARANG\" untuk membuat akun baru, atau pilih \"Masuk\" jika Anda sudah memiliki akun petani AgriSync.",
                                    color = AgriTheme.colors.textSecondary
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = { showWelcomeHelpDialog = false }) {
                                    Text(
                                        text = "Mengerti",
                                        fontWeight = FontWeight.Bold,
                                        color = AgriTheme.colors.primary
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AgriSyncHomeScreenMainPreview() {
    MyApplicationTheme {
        AgriSyncHomeScreen()
    }
}
