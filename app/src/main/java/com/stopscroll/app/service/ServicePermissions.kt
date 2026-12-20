package com.stopscroll.app.service

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import com.stopscroll.app.core.usage.UsageStatsHelper

object ServicePermissions {

    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGS = ":settings:show_fragment_args"

    fun isAccessibilityEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC)
        val expectedPackage = context.packageName
        return enabledServices.any { info ->
            info.resolveInfo?.serviceInfo?.packageName == expectedPackage
        }
    }

    fun isUsageStatsEnabled(context: Context): Boolean =
        UsageStatsHelper.hasUsageStatsPermission(context)

    /**
     * Opens Android Accessibility Settings with the standard AOSP highlight hint
     * pointing at StopScroll Feed Blocker. Users must always enable the toggle manually —
     * Android forbids apps from turning on AccessibilityService on a user's behalf.
     */
    fun openAccessibilitySettings(context: Context, showGuideToast: Boolean = true) {
        val componentKey = "${context.packageName}/${StopScrollAccessibilityService::class.java.name}"
        val highlightArgs = Bundle().apply {
            putString(EXTRA_FRAGMENT_ARG_KEY, componentKey)
        }
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(EXTRA_FRAGMENT_ARG_KEY, componentKey)
            putExtra(EXTRA_SHOW_FRAGMENT_ARGS, highlightArgs)
        }
        context.startActivity(intent)
        if (showGuideToast) {
            Toast.makeText(
                context,
                "Tap Downloaded apps → StopScroll Feed Blocker → Turn ON",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openUsageStatsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openAppInfoSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
