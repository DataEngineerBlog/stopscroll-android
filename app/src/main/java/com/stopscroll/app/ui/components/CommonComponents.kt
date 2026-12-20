package com.stopscroll.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stopscroll.app.data.model.Platform

fun platformIcon(platform: Platform): ImageVector = when (platform) {
    Platform.YOUTUBE_SHORTS -> Icons.Rounded.PlayCircle
    Platform.INSTAGRAM_REELS -> Icons.Rounded.CameraAlt
    Platform.TIKTOK -> Icons.Rounded.MusicNote
    Platform.FACEBOOK_REELS -> Icons.Rounded.Public
    Platform.SNAPCHAT_SPOTLIGHT -> Icons.Rounded.VideoLibrary
    Platform.REDDIT_WATCH -> Icons.Rounded.Forum
    Platform.X_VIDEO -> Icons.Rounded.AlternateEmail
    Platform.BROWSER_SHORTS -> Icons.Rounded.Language
}

fun platformAccent(platform: Platform): Color = when (platform) {
    Platform.YOUTUBE_SHORTS -> Color(0xFFDC2626)
    Platform.INSTAGRAM_REELS -> Color(0xFFC026D3)
    Platform.TIKTOK -> Color(0xFF0EA5E9)
    Platform.FACEBOOK_REELS -> Color(0xFF2563EB)
    Platform.SNAPCHAT_SPOTLIGHT -> Color(0xFFD97706)
    Platform.REDDIT_WATCH -> Color(0xFFEA580C)
    Platform.X_VIDEO -> Color(0xFF475569)
    Platform.BROWSER_SHORTS -> Color(0xFF0D9488)
}

fun formatDurationSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val hours = minutes / 60
    val remMin = minutes % 60
    return when {
        hours > 0 && remMin > 0 -> "${hours}h ${remMin}m"
        hours > 0 -> "${hours}h"
        minutes > 0 -> "${minutes}m"
        totalSeconds > 0 -> "${totalSeconds}s"
        else -> "0m"
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (caption != null) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PlatformIconBadge(platform: Platform, size: Dp = 42.dp) {
    val accent = platformAccent(platform)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = platformIcon(platform),
            contentDescription = platform.displayName,
            tint = accent,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Calm pulsing breathing circle inspired by "one sec" mindfulness interventions.
 */
@Composable
fun BreathingOrb(
    modifier: Modifier = Modifier,
    label: String = "Breathe in…"
) {
    val transition = rememberInfiniteTransition(label = "breath")
    val pulse by transition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = modifier.size(190.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(190.dp)) {
            drawCircle(color = container.copy(alpha = 0.45f), radius = (size.minDimension / 2f) * pulse)
            drawCircle(color = primary.copy(alpha = 0.25f), radius = (size.minDimension / 2.6f) * pulse)
            drawCircle(color = primary.copy(alpha = 0.72f), radius = (size.minDimension / 4.2f) * (0.85f + 0.15f * pulse))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}
