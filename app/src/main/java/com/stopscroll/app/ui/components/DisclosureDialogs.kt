package com.stopscroll.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * MANDATORY Google Play Store Prominent Disclosure for AccessibilityService API.
 * Shown IN-APP BEFORE redirecting the user to Android Accessibility Settings.
 */
@Composable
fun AccessibilityDisclosureDialog(
    onAgreeAndOpenSettings: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDecline,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Accessibility Service Disclosure",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "StopScroll uses the Android AccessibilityService API to detect when you open short-form video feeds (YouTube Shorts, Instagram Reels, TikTok, Facebook Reels, Snapchat Spotlight, and mobile browser /shorts or /reels URLs) and automatically exits them or shows a mindful pause screen.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DisclosureBullet("Regular YouTube videos, search, subscriptions, and Instagram DMs stay allowed.")
                        DisclosureBullet("Only specific layout container IDs, selected tab names, and browser URL bars are inspected locally in memory.")
                        DisclosureBullet("StopScroll never reads passwords, messages, comments, or keystrokes.")
                        DisclosureBullet("StopScroll has NO Internet permission — zero data is collected, stored off-device, or shared.")
                        DisclosureBullet("StopScroll is a self-control tool, not a disability accessibility tool (isAccessibilityTool=false).")
                    }
                }
                Text(
                    text = "By tapping \"Agree & Open Settings\", you consent to enabling the Accessibility Service solely for this feature. You can turn it off anytime in Android Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onAgreeAndOpenSettings) {
                Text("Agree & Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text("Not Now")
            }
        }
    )
}

/**
 * MANDATORY Prominent Disclosure before requesting optional UsageStatsManager access.
 */
@Composable
fun UsageStatsDisclosureDialog(
    onAgreeAndOpenSettings: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDecline,
        icon = {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Optional Usage Access Disclosure",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Usage Access is completely optional. If enabled, StopScroll reads today's foreground time for supported social apps via Android's UsageStatsManager so the Insights tab can compare total app time with blocked Shorts/Reels.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "All calculations happen strictly on your device. StopScroll has no Internet permission and never transmits or shares usage history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onAgreeAndOpenSettings) {
                Text("Agree & Enable")
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text("Skip")
            }
        }
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Privacy Policy (Offline-First)", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Last updated: December 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "1. Zero Data Collection\nStopScroll does not collect, sell, transmit, or share any personal or sensitive data. The app intentionally omits the android.permission.INTERNET permission, making network transmission impossible.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "2. AccessibilityService API\nUsed strictly to recognize short-form video feed containers inside user-enabled apps and trigger deterministic actions (Back press or mindful pause). Normal YouTube videos, chats, passwords, and keystrokes are never captured or logged.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "3. Optional UsageStatsManager\nUsed solely to display daily foreground app durations on-device in the Insights tab if you explicitly opt in.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "4. Package Visibility\nUses targeted <queries> declarations only for supported video/browser apps. StopScroll does NOT request QUERY_ALL_PACKAGES.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "5. Local Storage & Deletion\nBlock counts, schedules, and focus history are stored locally in Room and DataStore on your device. You can erase all data instantly from Settings → Clear Local Data or by uninstalling the app.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun AccessibilityGuideDialog(
    disclosureAccepted: Boolean,
    onOpenSettings: () -> Unit,
    onOpenRestrictedGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "How to Enable StopScroll",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "For your security, Android requires you to turn on Accessibility manually. StopScroll cannot enable it on your behalf.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DisclosureBullet(
                            if (disclosureAccepted) "1. ✓ Accessibility disclosure accepted."
                            else "1. Tap \"Open Settings\" and accept the Accessibility disclosure."
                        )
                        DisclosureBullet("2. In Android Accessibility Settings, tap \"Downloaded apps\" (or \"Installed apps\" on Samsung).")
                        DisclosureBullet("3. Tap \"StopScroll Feed Blocker\".")
                        DisclosureBullet("4. Toggle \"Use StopScroll Feed Blocker\" ON and tap \"Allow\".")
                        DisclosureBullet("5. Return to StopScroll — this guide clears automatically once active!")
                    }
                }
                Text(
                    text = "Menu names vary slightly by phone (Pixel: Downloaded apps, Samsung: Installed apps, Xiaomi/OnePlus: Downloaded services).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onOpenRestrictedGuide) {
                    Text("Seeing \"Restricted setting\"? Tap for help")
                }
            }
        },
        confirmButton = {
            Button(onClick = onOpenSettings) {
                Text(if (disclosureAccepted) "Open Settings" else "Review & Open")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
}

@Composable
fun RestrictedSettingsGuideDialog(
    onOpenAppInfo: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seeing \"Restricted Setting\"?", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Apps installed from Google Play enable Accessibility directly. If you are testing a sideloaded/debug APK on Android 13–16, Android disables the toggle until you allow restricted settings once:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(2.dp))
                DisclosureBullet("1. Tap \"Open App Info\" below.")
                DisclosureBullet("2. Tap the three-dot menu (⋮) in the top-right corner.")
                DisclosureBullet("3. Tap \"Allow restricted settings\" and confirm with PIN/biometrics.")
                DisclosureBullet("4. Return and enable StopScroll under Accessibility.")
            }
        },
        confirmButton = {
            Button(onClick = onOpenAppInfo) {
                Text("Open App Info")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It")
            }
        }
    )
}

@Composable
private fun DisclosureBullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
