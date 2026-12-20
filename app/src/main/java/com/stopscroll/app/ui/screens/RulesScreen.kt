package com.stopscroll.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.BlockSchedule
import com.stopscroll.app.data.model.BlockingMode
import com.stopscroll.app.data.model.Platform
import com.stopscroll.app.data.model.PlatformRule
import com.stopscroll.app.ui.components.PlatformIconBadge
import com.stopscroll.app.ui.components.SectionHeader
import com.stopscroll.app.ui.components.StatusPill
import com.stopscroll.app.ui.theme.SageEmerald
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RulesScreen(
    prefs: AppPreferences,
    onUpdateRule: (PlatformRule) -> Unit,
    onSaveSchedule: (BlockSchedule) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onSetSchedulesOnlyMode: (Boolean) -> Unit
) {
    var expandedPlatformId by remember { mutableStateOf<String?>(Platform.YOUTUBE_SHORTS.id) }
    var showAddSchedule by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Blocking Rules",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Customize Block All, One Reel, Daily Quota, or Mindful Pause per app",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(Platform.entries, key = { it.id }) { platform ->
            val rule = prefs.rules[platform] ?: PlatformRule(platform)
            val expanded = expandedPlatformId == platform.id

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedPlatformId = if (expanded) null else platform.id
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlatformIconBadge(platform)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = platform.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (rule.enabled) rule.mode.title else "Disabled",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (rule.enabled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { onUpdateRule(rule.copy(enabled = it)) }
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ ${platform.allowedLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageEmerald,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Text(
                                text = "Intervention Mode",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BlockingMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = rule.mode == mode,
                                        onClick = { onUpdateRule(rule.copy(mode = mode)) },
                                        label = { Text(mode.shortLabel) }
                                    )
                                }
                            }

                            Text(
                                text = rule.mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (rule.mode == BlockingMode.DAILY_QUOTA) {
                                Column {
                                    Text(
                                        text = "Daily allowance: ${rule.dailyQuotaLimit} short videos/day",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Slider(
                                        value = rule.dailyQuotaLimit.toFloat(),
                                        onValueChange = {
                                            onUpdateRule(rule.copy(dailyQuotaLimit = it.toInt()))
                                        },
                                        valueRange = 1f..25f,
                                        steps = 23
                                    )
                                }
                            }

                            if (platform == Platform.INSTAGRAM_REELS) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Allow DM-Shared Single Reel",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Watch 1 reel opened from DMs; block on next swipe",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = rule.allowDmSharedSingle,
                                        onCheckedChange = {
                                            onUpdateRule(rule.copy(allowDmSharedSingle = it))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Schedules Section
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                title = "Schedules",
                subtitle = "Automate stricter blocking during work, morning or bedtime",
                trailing = {
                    OutlinedButton(onClick = { showAddSchedule = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add")
                    }
                }
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Block only during active schedules",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Off = always block short-form feeds 24/7",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.schedulesEnabledOnlyMode,
                        onCheckedChange = onSetSchedulesOnlyMode
                    )
                }
            }
        }

        items(prefs.schedules, key = { it.id }) { schedule ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (schedule.enabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = schedule.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (schedule.strictOverride) {
                                StatusPill("Strict", MaterialTheme.colorScheme.tertiary)
                            }
                        }
                        Text(
                            text = "${schedule.formatTimeRange()} · ${schedule.formatDays()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = schedule.enabled,
                        onCheckedChange = { onSaveSchedule(schedule.copy(enabled = it)) }
                    )
                    IconButton(onClick = { onDeleteSchedule(schedule.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete schedule",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddSchedule) {
        AddScheduleDialog(
            onSave = {
                onSaveSchedule(it)
                showAddSchedule = false
            },
            onDismiss = { showAddSchedule = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddScheduleDialog(
    onSave: (BlockSchedule) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("Study Block") }
    var startHour by remember { mutableIntStateOf(18) }
    var endHour by remember { mutableIntStateOf(21) }
    var strict by remember { mutableStateOf(true) }
    var selectedDays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5)) }
    val dayNames = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Schedule", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Schedule name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Start: %02d:00".format(startHour),
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = startHour.toFloat(),
                    onValueChange = { startHour = it.toInt() },
                    valueRange = 0f..23f,
                    steps = 22
                )
                Text(
                    text = "End: %02d:00".format(endHour),
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = endHour.toFloat(),
                    onValueChange = { endHour = it.toInt() },
                    valueRange = 0f..23f,
                    steps = 22
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayNames.forEach { (day, label) ->
                        FilterChip(
                            selected = day in selectedDays,
                            onClick = {
                                selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day
                            },
                            label = { Text(label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Strict lock during window", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = strict, onCheckedChange = { strict = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BlockSchedule(
                            id = UUID.randomUUID().toString().take(8),
                            name = name.ifBlank { "Focus Window" },
                            startHour = startHour,
                            startMinute = 0,
                            endHour = endHour,
                            endMinute = 0,
                            daysOfWeek = selectedDays.ifEmpty { setOf(1, 2, 3, 4, 5) },
                            enabled = true,
                            strictOverride = strict
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
