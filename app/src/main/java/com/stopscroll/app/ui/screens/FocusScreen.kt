package com.stopscroll.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.FrictionType
import com.stopscroll.app.ui.components.FrictionChallengeDialog
import com.stopscroll.app.ui.components.SectionHeader
import com.stopscroll.app.ui.components.SetPinDialog
import com.stopscroll.app.ui.theme.WarmAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(
    prefs: AppPreferences,
    nowMillis: Long,
    onStartFocus: (String, Int) -> Unit,
    onStopFocus: () -> Unit,
    onEnableStrictFor: (Int) -> Unit,
    onUnlockStrict: () -> Unit,
    onSelectFrictionType: (FrictionType) -> Unit,
    onSavePin: (String) -> Unit,
    onSetDailyBreakPasses: (Int) -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var selectedPresetLabel by remember { mutableStateOf("Pomodoro") }
    var showUnlockFocusDialog by remember { mutableStateOf(false) }
    var showUnlockStrictDialog by remember { mutableStateOf(false) }
    var showSetPinDialog by remember { mutableStateOf(false) }

    val focusActive = prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > nowMillis
    val remainingSec = if (focusActive) {
        ((prefs.focusSession.endsAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    } else {
        selectedMinutes * 60L
    }
    val totalSec = if (focusActive) prefs.focusSession.totalSeconds.coerceAtLeast(1) else selectedMinutes * 60
    val progress = if (focusActive) {
        1f - (remainingSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val strictActive = prefs.strictModeUntilMillis > nowMillis
    val strictRemMin = ((prefs.strictModeUntilMillis - nowMillis) / 60_000L).coerceAtLeast(0L)

    val presets = listOf(
        "Quick Sprint" to 15,
        "Pomodoro" to 25,
        "Deep Work" to 45,
        "Flow State" to 60,
        "Study Block" to 90
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Focus & Commitment",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pomodoro timer, Strict Mode lock & mindful friction controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Circular Focus Timer Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val activeColor = MaterialTheme.colorScheme.primary

                    Box(
                        modifier = Modifier.size(210.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(210.dp)) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = activeColor,
                                startAngle = -90f,
                                sweepAngle = if (focusActive) 360f * progress else 360f * 0.03f,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "%02d:%02d".format(remainingSec / 60, remainingSec % 60),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (focusActive) prefs.focusSession.label else selectedPresetLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!focusActive) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presets.forEach { (label, mins) ->
                                FilterChip(
                                    selected = selectedMinutes == mins,
                                    onClick = {
                                        selectedMinutes = mins
                                        selectedPresetLabel = label
                                    },
                                    label = { Text("${mins}m") }
                                )
                            }
                        }

                        Button(
                            onClick = { onStartFocus(selectedPresetLabel, selectedMinutes) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Text("Start Focus Session", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Text(
                            text = "All enabled short-form feeds are strictly blocked during this session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showUnlockFocusDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Text("End Early (Challenge)")
                        }
                    }
                }
            }
        }

        // Strict Mode Lock Card
        item {
            SectionHeader(
                title = "Strict Mode Lock",
                subtitle = "Voluntary commitment friction — never abuses Device Admin"
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (strictActive) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (strictActive) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (strictActive) WarmAmber else MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = if (strictActive) "Strict Mode Locked (${strictRemMin}m left)" else "Strict Mode Unlocked",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Prevents break passes and weakening rules until the timer expires or you complete your chosen challenge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!strictActive) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("30m" to 30, "1h" to 60, "4h" to 240, "24h" to 1440).forEach { (label, mins) ->
                                OutlinedButton(onClick = { onEnableStrictFor(mins) }) {
                                    Text("Lock $label")
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { showUnlockStrictDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Unlock Early via Challenge")
                        }
                    }
                }
            }
        }

        // Friction Challenge Picker
        item {
            SectionHeader(
                title = "Commitment Friction Style",
                subtitle = "Used when pausing protection or unlocking Strict Mode"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrictionType.entries.forEach { type ->
                        val selected = prefs.frictionType == type
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            onClick = {
                                if (type == FrictionType.PIN_CODE && prefs.pinHash.isBlank()) {
                                    showSetPinDialog = true
                                } else {
                                    onSelectFrictionType(type)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = type.title + if (selected) "  ✓" else "",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = type.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (prefs.frictionType == FrictionType.PIN_CODE || prefs.pinHash.isNotBlank()) {
                        OutlinedButton(onClick = { showSetPinDialog = true }) {
                            Text(if (prefs.pinHash.isBlank()) "Set 4-Digit PIN" else "Change 4-Digit PIN")
                        }
                    }
                }
            }
        }

        // Daily Break Passes Config
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Daily 5-min Break Passes: ${prefs.dailyBreakPassesTotal}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Used today: ${prefs.dailyBreakPassesUsed} of ${prefs.dailyBreakPassesTotal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = prefs.dailyBreakPassesTotal.toFloat(),
                        onValueChange = { onSetDailyBreakPasses(it.toInt()) },
                        valueRange = 0f..8f,
                        steps = 7
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showUnlockFocusDialog) {
        FrictionChallengeDialog(
            title = "End Focus Session Early?",
            subtitle = "Take a moment before ending ${prefs.focusSession.label}.",
            frictionType = prefs.frictionType,
            storedPinHash = prefs.pinHash,
            onUnlocked = {
                showUnlockFocusDialog = false
                onStopFocus()
            },
            onDismiss = { showUnlockFocusDialog = false }
        )
    }

    if (showUnlockStrictDialog) {
        FrictionChallengeDialog(
            title = "Unlock Strict Mode?",
            subtitle = "Complete your commitment challenge to unlock early.",
            frictionType = prefs.frictionType,
            storedPinHash = prefs.pinHash,
            onUnlocked = {
                showUnlockStrictDialog = false
                onUnlockStrict()
            },
            onDismiss = { showUnlockStrictDialog = false }
        )
    }

    if (showSetPinDialog) {
        SetPinDialog(
            onSavePin = { pin ->
                onSavePin(pin)
                showSetPinDialog = false
            },
            onDismiss = { showSetPinDialog = false }
        )
    }
}
