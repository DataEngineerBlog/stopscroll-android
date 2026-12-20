package com.stopscroll.app.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.stopscroll.app.MainActivity
import com.stopscroll.app.StopScrollApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Quick Settings Tile letting users see protection status and pause/resume in one tap.
 * If Strict Mode or a Focus Session is active, opens the app so commitment rules are respected.
 */
class StopScrollTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val app = application as StopScrollApp
        scope.launch {
            val prefs = app.preferencesRepository.preferencesFlow.first()
            val now = System.currentTimeMillis()
            val locked = prefs.strictModeUntilMillis > now ||
                (prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > now)

            if (locked || !ServicePermissions.isAccessibilityEnabled(this@StopScrollTileService)) {
                val intent = Intent(this@StopScrollTileService, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val pi = android.app.PendingIntent.getActivity(
                        this@StopScrollTileService,
                        0,
                        intent,
                        android.app.PendingIntent.FLAG_IMMUTABLE
                    )
                    startActivityAndCollapse(pi)
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(intent)
                }
            } else {
                app.preferencesRepository.setGlobalProtectionEnabled(!prefs.globalProtectionEnabled)
                refreshTile()
            }
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val app = application as StopScrollApp
        scope.launch {
            val prefs = app.preferencesRepository.preferencesFlow.first()
            val serviceOn = ServicePermissions.isAccessibilityEnabled(this@StopScrollTileService)
            val now = System.currentTimeMillis()
            val paused = prefs.pausedUntilMillis > now
            val active = serviceOn && prefs.globalProtectionEnabled && !paused

            tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.label = "StopScroll"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = when {
                    !serviceOn -> "Setup needed"
                    prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > now -> "Focusing"
                    paused -> "Break active"
                    active -> "Protected"
                    else -> "Paused"
                }
            }
            tile.updateTile()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
