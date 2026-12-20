package com.stopscroll.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.stopscroll.app.core.security.PinHasher
import com.stopscroll.app.data.model.FrictionType
import kotlinx.coroutines.delay

private const val GROUNDING_PHRASE = "I choose focus over endless scrolling"

/**
 * WallHabit / Freedom inspired voluntary commitment friction dialog.
 * Supports Hold-to-Unlock (5s), Grounding Phrase typing, or local 4-Digit PIN.
 */
@Composable
fun FrictionChallengeDialog(
    title: String,
    subtitle: String,
    frictionType: FrictionType,
    storedPinHash: String,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    // Fall back to Hold-to-Unlock if PIN is chosen but not configured yet
    val effectiveType = if (frictionType == FrictionType.PIN_CODE && storedPinHash.isBlank()) {
        FrictionType.HOLD_BUTTON
    } else {
        frictionType
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (effectiveType) {
                    FrictionType.HOLD_BUTTON -> HoldToUnlockControl(
                        holdSeconds = 5,
                        onCompleted = onUnlocked
                    )

                    FrictionType.TYPING_PHRASE -> PhraseChallengeControl(
                        targetPhrase = GROUNDING_PHRASE,
                        onCompleted = onUnlocked
                    )

                    FrictionType.PIN_CODE -> PinChallengeControl(
                        storedPinHash = storedPinHash,
                        onCompleted = onUnlocked
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Focusing")
            }
        }
    )
}

@Composable
fun HoldToUnlockControl(
    holdSeconds: Int = 5,
    buttonLabel: String = "Press & Hold ${holdSeconds}s to Confirm",
    onCompleted: () -> Unit
) {
    var holding by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 80),
        label = "holdProgress"
    )

    LaunchedEffect(holding) {
        if (holding) {
            val steps = holdSeconds * 20
            for (i in 1..steps) {
                if (!holding) break
                progress = i.toFloat() / steps
                delay(50)
            }
            if (holding && progress >= 1f) {
                onCompleted()
            }
        } else {
            progress = 0f
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            holding = true
                            tryAwaitRelease()
                            holding = false
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(animatedProgress)
                    .height(54.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = if (holding) "Keep holding… ${((1f - animatedProgress) * holdSeconds).toInt() + 1}s" else buttonLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (animatedProgress > 0.55f) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

@Composable
private fun PhraseChallengeControl(
    targetPhrase: String,
    onCompleted: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val matched = input.trim().equals(targetPhrase, ignoreCase = true)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Type: \"$targetPhrase\"",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            placeholder = { Text("Enter the phrase exactly") },
            singleLine = false,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onCompleted,
            enabled = matched,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirm & Unlock")
        }
    }
}

@Composable
private fun PinChallengeControl(
    storedPinHash: String,
    onCompleted: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = pin,
            onValueChange = {
                if (it.length <= 6 && it.all(Char::isDigit)) {
                    pin = it
                    error = null
                }
            },
            label = { Text("Enter PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            isError = error != null,
            supportingText = error?.let { msg -> { Text(msg) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (PinHasher.verify(pin, storedPinHash)) {
                    onCompleted()
                } else {
                    error = "Incorrect PIN"
                }
            },
            enabled = pin.length >= 4,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify PIN")
        }
    }
}

@Composable
fun SetPinDialog(
    onSavePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    val valid = pin.length == 4 && pin == confirmPin

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set 4-Digit Strict PIN", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Stored only as a local SHA-256 hash on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text("New 4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = confirmPin.length == 4 && confirmPin != pin,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSavePin(pin) },
                enabled = valid
            ) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
