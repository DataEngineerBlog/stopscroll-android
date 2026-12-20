package com.stopscroll.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stopscroll.app.service.StopScrollAccessibilityService
import com.stopscroll.app.ui.components.BreathingOrb
import com.stopscroll.app.ui.theme.StopScrollTheme
import kotlinx.coroutines.delay

/**
 * Calm, standard Activity shown for Mindful Pause, Quota Check, or optional Block Screen.
 * Replaces intrusive SYSTEM_ALERT_WINDOW overlays for full Android 15/16 & Play Store compliance.
 */
class InterventionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val platformId = intent.getStringExtra(EXTRA_PLATFORM_ID).orEmpty()
        val platformName = intent.getStringExtra(EXTRA_PLATFORM_NAME) ?: "Short-Form Feed"
        val reason = intent.getStringExtra(EXTRA_REASON) ?: "Take a mindful pause before scrolling."
        val actionTag = intent.getStringExtra(EXTRA_ACTION_TAG) ?: "MINDFUL_PAUSE"
        val breathSeconds = intent.getIntExtra(EXTRA_BREATH_SECONDS, 6).coerceIn(4, 15)
        val canContinueBriefly = actionTag == "MINDFUL_PAUSE" || actionTag == "QUOTA_CHECK"

        setContent {
            StopScrollTheme {
                var secondsLeft by remember { mutableIntStateOf(breathSeconds) }

                LaunchedEffect(Unit) {
                    while (secondsLeft > 0) {
                        delay(1000L)
                        secondsLeft--
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = platformName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Pause & Breathe",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        BreathingOrb(
                            label = if (secondsLeft > 0) "${secondsLeft}s" else "Ready"
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { goHomeAndFinish() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Go Back — Protect My Focus", fontWeight = FontWeight.SemiBold)
                            }

                            if (canContinueBriefly) {
                                OutlinedButton(
                                    onClick = {
                                        if (platformId.isNotBlank()) {
                                            StopScrollAccessibilityService.grantTemporaryContinue(
                                                platformId = platformId,
                                                durationMillis = 2 * 60_000L
                                            )
                                        }
                                        finish()
                                    },
                                    enabled = secondsLeft == 0,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        if (secondsLeft > 0) "Continue briefly in ${secondsLeft}s"
                                        else "Continue for 2 minutes"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun goHomeAndFinish() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_PLATFORM_ID = "extra_platform_id"
        const val EXTRA_PLATFORM_NAME = "extra_platform_name"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_REASON = "extra_reason"
        const val EXTRA_ACTION_TAG = "extra_action_tag"
        const val EXTRA_BREATH_SECONDS = "extra_breath_seconds"
    }
}
