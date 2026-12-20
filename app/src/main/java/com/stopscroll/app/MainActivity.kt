package com.stopscroll.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.stopscroll.app.service.ServicePermissions
import com.stopscroll.app.ui.components.AccessibilityDisclosureDialog
import com.stopscroll.app.ui.components.AccessibilityGuideDialog
import com.stopscroll.app.ui.components.FrictionChallengeDialog
import com.stopscroll.app.ui.components.PrivacyPolicyDialog
import com.stopscroll.app.ui.components.RestrictedSettingsGuideDialog
import com.stopscroll.app.ui.components.UsageStatsDisclosureDialog
import com.stopscroll.app.ui.screens.FocusScreen
import com.stopscroll.app.ui.screens.HomeScreen
import com.stopscroll.app.ui.screens.InsightsScreen
import com.stopscroll.app.ui.screens.OnboardingScreen
import com.stopscroll.app.ui.screens.RulesScreen
import com.stopscroll.app.ui.screens.SettingsScreen
import com.stopscroll.app.ui.state.MainViewModel
import com.stopscroll.app.ui.theme.StopScrollTheme

private enum class NavDestination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    RULES("rules", "Rules", Icons.Rounded.Tune),
    FOCUS("focus", "Focus", Icons.Rounded.Timer),
    INSIGHTS("insights", "Insights", Icons.Rounded.BarChart),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StopScrollRoot(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
    }
}

@Composable
private fun StopScrollRoot(viewModel: MainViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val accessibilityEnabled by viewModel.accessibilityEnabled.collectAsStateWithLifecycle()
    val usageStatsEnabled by viewModel.usageStatsEnabled.collectAsStateWithLifecycle()
    val blockedToday by viewModel.blockedToday.collectAsStateWithLifecycle()
    val savedSecondsToday by viewModel.savedSecondsToday.collectAsStateWithLifecycle()
    val totalBlocked by viewModel.totalBlocked.collectAsStateWithLifecycle()
    val totalSavedSeconds by viewModel.totalSavedSeconds.collectAsStateWithLifecycle()
    val focusMinutesToday by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val totalFocusCompleted by viewModel.totalFocusCompleted.collectAsStateWithLifecycle()
    val streakDays by viewModel.currentStreakDays.collectAsStateWithLifecycle()
    val weeklySeries by viewModel.weeklySeries.collectAsStateWithLifecycle()
    val platformBreakdown by viewModel.platformBreakdown.collectAsStateWithLifecycle()
    val hourlyDistribution by viewModel.hourlyDistribution.collectAsStateWithLifecycle()
    val recentEvents by viewModel.recentEvents.collectAsStateWithLifecycle()
    val usageSummaries by viewModel.usageSummaries.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current

    var showAccessibilityDisclosure by remember { mutableStateOf(false) }
    var showAccessibilityGuide by remember { mutableStateOf(false) }
    var showUsageDisclosure by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showRestrictedGuide by remember { mutableStateOf(false) }
    var pendingPauseChallenge by remember { mutableStateOf(false) }
    var previousAccessibilityState by remember { mutableStateOf(accessibilityEnabled) }
    var showEnabledSuccessBanner by remember { mutableStateOf(false) }

    LaunchedEffect(accessibilityEnabled) {
        if (!previousAccessibilityState && accessibilityEnabled) {
            showEnabledSuccessBanner = true
        } else if (!accessibilityEnabled) {
            showEnabledSuccessBanner = false
        }
        previousAccessibilityState = accessibilityEnabled
    }

    StopScrollTheme(themePreference = prefs.themePreference) {
        if (!prefs.onboardingCompleted) {
            OnboardingScreen(
                onRequestEnableAccessibility = { showAccessibilityDisclosure = true },
                onFinishWithoutEnabling = { viewModel.completeOnboarding() }
            )
        } else {
            val navController = rememberNavController()
            val backStack by navController.currentBackStackEntryAsState()
            val currentRoute = backStack?.destination?.route ?: NavDestination.HOME.route

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(NavDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    NavHost(
                        navController = navController,
                        startDestination = NavDestination.HOME.route
                    ) {
                        composable(NavDestination.HOME.route) {
                            HomeScreen(
                                prefs = prefs,
                                accessibilityEnabled = accessibilityEnabled,
                                showEnabledSuccessBanner = showEnabledSuccessBanner,
                                blockedToday = blockedToday,
                                savedSecondsToday = savedSecondsToday,
                                streakDays = streakDays,
                                focusMinutesToday = focusMinutesToday,
                                nowMillis = nowMillis,
                                onRequestEnableAccessibility = { showAccessibilityDisclosure = true },
                                onOpenAccessibilityDirectly = {
                                    ServicePermissions.openAccessibilitySettings(context, showGuideToast = true)
                                },
                                onShowAccessibilityGuide = { showAccessibilityGuide = true },
                                onShowRestrictedGuide = { showRestrictedGuide = true },
                                onRefreshStatus = { viewModel.refreshPermissions() },
                                onDismissEnabledBanner = { showEnabledSuccessBanner = false },
                                onToggleGlobal = { enable ->
                                    if (!enable && viewModel.isStrictLocked()) {
                                        pendingPauseChallenge = true
                                    } else {
                                        viewModel.setGlobalProtection(enable)
                                    }
                                },
                                onTogglePlatform = { updated -> viewModel.updateRule(updated) },
                                onStartQuickFocus = { mins ->
                                    viewModel.startFocusSession("Deep Focus", mins)
                                },
                                onTakeBreakPass = { viewModel.consumeBreakPass(5) },
                                onNavigateToRules = {
                                    navController.navigate(NavDestination.RULES.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onNavigateToFocus = {
                                    navController.navigate(NavDestination.FOCUS.route) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(NavDestination.RULES.route) {
                            RulesScreen(
                                prefs = prefs,
                                onUpdateRule = { viewModel.updateRule(it) },
                                onSaveSchedule = { viewModel.saveSchedule(it) },
                                onDeleteSchedule = { viewModel.deleteSchedule(it) },
                                onSetSchedulesOnlyMode = { viewModel.setSchedulesOnlyMode(it) }
                            )
                        }

                        composable(NavDestination.FOCUS.route) {
                            FocusScreen(
                                prefs = prefs,
                                nowMillis = nowMillis,
                                onStartFocus = { label, mins -> viewModel.startFocusSession(label, mins) },
                                onStopFocus = { viewModel.stopFocusSessionEarly() },
                                onEnableStrictFor = { mins -> viewModel.enableStrictModeFor(mins) },
                                onUnlockStrict = { viewModel.unlockStrictMode() },
                                onSelectFrictionType = { viewModel.setFrictionType(it) },
                                onSavePin = { viewModel.savePin(it) },
                                onSetDailyBreakPasses = { viewModel.setDailyBreakPassesTotal(it) }
                            )
                        }

                        composable(NavDestination.INSIGHTS.route) {
                            InsightsScreen(
                                totalBlocked = totalBlocked,
                                totalSavedSeconds = totalSavedSeconds,
                                totalFocusCompleted = totalFocusCompleted,
                                streakDays = streakDays,
                                weeklySeries = weeklySeries,
                                platformBreakdown = platformBreakdown,
                                hourlyDistribution = hourlyDistribution,
                                recentEvents = recentEvents,
                                usageStatsEnabled = usageStatsEnabled,
                                usageSummaries = usageSummaries,
                                onRequestEnableUsageStats = { showUsageDisclosure = true }
                            )
                        }

                        composable(NavDestination.SETTINGS.route) {
                            SettingsScreen(
                                prefs = prefs,
                                accessibilityEnabled = accessibilityEnabled,
                                usageStatsEnabled = usageStatsEnabled,
                                onRequestEnableAccessibility = { showAccessibilityDisclosure = true },
                                onRequestEnableUsageStats = { showUsageDisclosure = true },
                                onShowPrivacyPolicy = { showPrivacyPolicy = true },
                                onShowRestrictedGuide = { showRestrictedGuide = true },
                                onSetShowInterventionScreen = { viewModel.setShowInterventionScreen(it) },
                                onSetBreathingDuration = { viewModel.setBreathingDuration(it) },
                                onSetThemePreference = { viewModel.setThemePreference(it) },
                                onClearLocalData = { viewModel.clearLocalData() }
                            )
                        }
                    }
                }
            }
        }

        // Mandatory Play-Store-Compliant Prominent Disclosure Dialogs
        if (showAccessibilityDisclosure) {
            AccessibilityDisclosureDialog(
                onAgreeAndOpenSettings = {
                    showAccessibilityDisclosure = false
                    viewModel.acceptAccessibilityDisclosure()
                    viewModel.completeOnboarding()
                    ServicePermissions.openAccessibilitySettings(context)
                },
                onDecline = { showAccessibilityDisclosure = false }
            )
        }

        if (showAccessibilityGuide) {
            AccessibilityGuideDialog(
                disclosureAccepted = prefs.accessibilityDisclosureAccepted,
                onOpenSettings = {
                    showAccessibilityGuide = false
                    if (prefs.accessibilityDisclosureAccepted) {
                        ServicePermissions.openAccessibilitySettings(context, showGuideToast = true)
                    } else {
                        showAccessibilityDisclosure = true
                    }
                },
                onOpenRestrictedGuide = {
                    showAccessibilityGuide = false
                    showRestrictedGuide = true
                },
                onDismiss = { showAccessibilityGuide = false }
            )
        }

        if (showUsageDisclosure) {
            UsageStatsDisclosureDialog(
                onAgreeAndOpenSettings = {
                    showUsageDisclosure = false
                    viewModel.acceptUsageStatsDisclosure()
                    ServicePermissions.openUsageStatsSettings(context)
                },
                onDecline = { showUsageDisclosure = false }
            )
        }

        if (showPrivacyPolicy) {
            PrivacyPolicyDialog(onDismiss = { showPrivacyPolicy = false })
        }

        if (showRestrictedGuide) {
            RestrictedSettingsGuideDialog(
                onOpenAppInfo = {
                    showRestrictedGuide = false
                    ServicePermissions.openAppInfoSettings(context)
                },
                onDismiss = { showRestrictedGuide = false }
            )
        }

        if (pendingPauseChallenge) {
            FrictionChallengeDialog(
                title = "Pause Protection?",
                subtitle = "Strict Mode or Focus Mode is currently active. Complete your challenge to pause.",
                frictionType = prefs.frictionType,
                storedPinHash = prefs.pinHash,
                onUnlocked = {
                    pendingPauseChallenge = false
                    viewModel.unlockStrictMode()
                    viewModel.setGlobalProtection(false)
                },
                onDismiss = { pendingPauseChallenge = false }
            )
        }
    }
}
