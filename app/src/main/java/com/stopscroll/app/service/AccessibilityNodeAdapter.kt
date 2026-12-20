package com.stopscroll.app.service

import android.view.accessibility.AccessibilityNodeInfo
import com.stopscroll.app.core.detection.NodeSnapshot

/**
 * Safely converts an Android [AccessibilityNodeInfo] tree into a bounded, immutable [NodeSnapshot].
 * Limits depth and node count to avoid CPU/memory overhead on heavy social media layouts.
 */
object AccessibilityNodeAdapter {

    private const val MAX_DEPTH = 14
    private const val MAX_NODES = 180

    fun snapshot(root: AccessibilityNodeInfo?): NodeSnapshot? {
        if (root == null) return null
        val counter = intArrayOf(0)
        return convertNode(root, depth = 0, counter = counter)
    }

    private fun convertNode(
        node: AccessibilityNodeInfo,
        depth: Int,
        counter: IntArray
    ): NodeSnapshot {
        counter[0]++
        val children = if (depth < MAX_DEPTH && counter[0] < MAX_NODES && node.childCount > 0) {
            val list = ArrayList<NodeSnapshot>(minOf(node.childCount, 24))
            for (i in 0 until node.childCount) {
                if (counter[0] >= MAX_NODES) break
                val child = node.getChild(i) ?: continue
                try {
                    list.add(convertNode(child, depth + 1, counter))
                } finally {
                    @Suppress("DEPRECATION")
                    child.recycle()
                }
            }
            list
        } else {
            emptyList()
        }

        // Only capture text for browser URL bars (never capture message/post/password text)
        val viewId = node.viewIdResourceName
        val isUrlBar = viewId != null && (
            viewId.contains("url_bar") ||
                viewId.contains("location_bar_text") ||
                viewId.contains("mozac_browser_toolbar_url_view") ||
                viewId.contains("search_box_text")
            )
        val safeText = when {
            isUrlBar -> node.text?.toString()
            node.isSelected -> node.text?.toString()
            else -> null
        }

        return NodeSnapshot(
            viewId = viewId,
            contentDescription = if (node.isSelected) node.contentDescription?.toString() else null,
            text = safeText,
            isSelected = node.isSelected,
            isVisibleToUser = node.isVisibleToUser,
            isScrollable = node.isScrollable,
            children = children
        )
    }
}
