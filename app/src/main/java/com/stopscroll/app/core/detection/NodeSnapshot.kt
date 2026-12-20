package com.stopscroll.app.core.detection

/**
 * Lightweight, immutable snapshot of an accessibility node tree.
 * Decouples detection logic from Android framework classes for fast, deterministic JVM unit tests.
 */
data class NodeSnapshot(
    val viewId: String? = null,
    val contentDescription: String? = null,
    val text: String? = null,
    val isSelected: Boolean = false,
    val isVisibleToUser: Boolean = true,
    val isScrollable: Boolean = false,
    val children: List<NodeSnapshot> = emptyList()
) {
    fun flattenVisible(maxNodes: Int = 180): List<NodeSnapshot> {
        val result = ArrayList<NodeSnapshot>(64)
        val queue = ArrayDeque<NodeSnapshot>()
        queue.add(this)
        while (queue.isNotEmpty() && result.size < maxNodes) {
            val current = queue.removeFirst()
            if (!current.isVisibleToUser) continue
            result.add(current)
            for (child in current.children) {
                if (child.isVisibleToUser) {
                    queue.add(child)
                }
            }
        }
        return result
    }
}

enum class DetectionStatus {
    /** Active short-form video feed detected (should trigger rule engine). */
    SHORT_FEED_DETECTED,

    /** Explicitly recognized non-short content (e.g., regular YouTube video player). */
    ALLOWED_LONG_FORM,

    /** Direct Messages screen detected (used for optional DM-share single reel exception). */
    DIRECT_MESSAGES_ACTIVE,

    /** Normal feed / search / settings / unrecognized view. */
    NEUTRAL
}

data class DetectionResult(
    val status: DetectionStatus,
    val matchedRule: String? = null
)
