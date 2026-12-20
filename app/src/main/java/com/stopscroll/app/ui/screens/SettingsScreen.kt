package com.stopscroll.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.ThemePreference
import com.stopscroll.app.ui.components.SectionHeader
import com.stopscroll.app.ui.components.StatusPill
import com.stopscroll.app.ui.theme.SageEmerald
import com.stopscroll.app.ui.theme.WarmAmber

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    accessibilityEnabled: Boolean,
    usageStatsEnabled: Boolean,
    onRequestEnableAccessibility: () -> Unit,
    onRequestEnableUsageStats: () -> Unit,
    onShowPrivacyPolicy: () -> Unit,
    onShowRestrictedGuide: () -> Unit,
    onSetShowInterventionScreen: (Boolean) -> Unit,
    onSetBreathingDuration: (Int) -> Unit,
    onSetThemePreference: (ThemePreference) -> Unit,
    onClearLocalData: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings & Privacy",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Transparent permissions, disclosures & Play Store compliance",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Permissions Health
        item {
            SectionHeader(title = "Permissions Status")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Accessibility Service", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Required to detect Shorts & Reels feeds",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (accessibilityEnabled) {
                            StatusPill("Active", SageEmerald)
                        } else {
                            Button(onClick = onRequestEnableAccessibility) {
                                Text("Enable")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Usage Access (Optional)", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Adds daily app time comparison in Insights",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (usageStatsEnabled) {
                            StatusPill("Active", SageEmerald)
                        } else {
                            OutlinedButton(onClick = onRequestEnableUsageStats) {
                                Text("Enable")
                            }
                        }
                    }
                }
            }
        }

        // Behavior Preferences
        item {
            SectionHeader(title = "Intervention Preferences")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Calm Screen on Block All", fontWeight = FontWeight.Medium)
                            Text(
                                "Off = instant silent Back exit (fastest)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.showInterventionScreen,
                            onCheckedChange = onSetShowInterventionScreen
                        )
                    }

                    Column {
                        Text(
                            text = "Mindful Breathing Duration: ${prefs.breathingDurationSeconds}s",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = prefs.breathingDurationSeconds.toFloat(),
                            onValueChange = { onSetBreathingDuration(it.toInt()) },
                            valueRange = 4f..15f,
                            steps = 10
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemePreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = prefs.themePreference == pref,
                                    onClick = { onSetThemePreference(pref) },
                                    label = { Text(pref.label) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Google Play Compliance Summary
        item {
            SectionHeader(title = "Google Play Compliance Summary")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComplianceRow("Targets Android 16 (API 36) with Edge-to-Edge UI")
                    ComplianceRow("isAccessibilityTool = false (non-disability self-control tool)")
                    ComplianceRow("In-app Prominent Disclosure before every permission")
                    ComplianceRow("Zero INTERNET permission — 100% offline privacy")
                    ComplianceRow("No QUERY_ALL_PACKAGES, no overlays, no Device Admin")
                }
            }
        }

        // Disclosures & Legal Actions
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextButton(onClick = onShowPrivacyPolicy, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Policy, contentDescription = null)
                            Text("View Offline Privacy Policy")
                        }
                    }
                    TextButton(onClick = onRequestEnableAccessibility, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null)
                            Text("Review Accessibility Disclosure")
                        }
                    }
                    TextButton(onClick = onShowRestrictedGuide, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null)
                            Text("Android 13+ Restricted Settings Help")
                        }
                    }
                }
            }
        }

        // Data Management
        item {
            OutlinedButton(
                onClick = { confirmClear = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                Text("  Clear Local History & Stats")
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = WarmAmber
                )
                Text(
                    text = "  StopScroll v1.0.0 · Local-First · No Ads",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear Local Data?", fontWeight = FontWeight.Bold) },
            text = {
                Text("This erases your blocked events history, streak, and completed focus session log from this device. Your rules and schedules stay intact.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLocalData()
                        confirmClear = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ComplianceRow(label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = SageEmerald
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
