package com.stopscroll.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class OnboardingPage(
    val icon: ImageVector,
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>
)

@Composable
fun OnboardingScreen(
    onRequestEnableAccessibility: () -> Unit,
    onFinishWithoutEnabling: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                icon = Icons.Rounded.PlayCircle,
                badge = "SURGICAL BLOCKING",
                title = "Block Shorts & Reels.\nKeep YouTube Videos.",
                description = "StopScroll removes the endless vertical scroll traps while preserving everything useful inside your favorite apps.",
                highlights = listOf(
                    "YouTube long-form videos, search & subscriptions stay open",
                    "Instagram DMs, Stories & regular posts stay untouched",
                    "TikTok, Facebook Reels, Spotlight & mobile browser /shorts covered"
                )
            ),
            OnboardingPage(
                icon = Icons.Rounded.Shield,
                badge = "ALL-IN-ONE TOOLKIT",
                title = "Every Anti-Scroll Feature\nin One Calm App",
                description = "Combining the best ideas from Play Store digital wellbeing apps without bloat or subscriptions.",
                highlights = listOf(
                    "Block All, One Reel, Daily Quota & Mindful Breathing modes",
                    "Allow single friend-shared Instagram Reels from DMs",
                    "Pomodoro Focus Timer, Schedules, Strict Mode & Streaks"
                )
            ),
            OnboardingPage(
                icon = Icons.Rounded.Lock,
                badge = "PLAY STORE COMPLIANT & PRIVATE",
                title = "100% On-Device.\nZero Data Collected.",
                description = "To detect Shorts and Reels, StopScroll asks for Android Accessibility permission only after showing a clear disclosure.",
                highlights = listOf(
                    "No Internet permission — impossible to send data off-device",
                    "No QUERY_ALL_PACKAGES, no overlays, no Device Admin lock-in",
                    "Never reads passwords, messages, comments, or keystrokes"
                )
            )
        )
    }

    var pageIndex by remember { mutableIntStateOf(0) }
    val page = pages[pageIndex]

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (pageIndex < pages.lastIndex) {
                    TextButton(onClick = { pageIndex = pages.lastIndex }) {
                        Text("Skip")
                    }
                } else {
                    Spacer(Modifier.height(40.dp))
                }
            }

            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = page.badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    page.highlights.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (idx == pageIndex) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == pageIndex) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (pageIndex < pages.lastIndex) {
                Button(
                    onClick = { pageIndex++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onRequestEnableAccessibility,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Review Disclosure & Enable", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onFinishWithoutEnabling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Explore App First")
                }
            }
        }
    }
}
