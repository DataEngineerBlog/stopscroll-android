package com.stopscroll.app.core.detection

import com.stopscroll.app.data.model.Platform

/**
 * Pure, deterministic detector that inspects a [NodeSnapshot] for a target [Platform].
 *
 * Design guarantees:
 * 1. YouTube Shorts players are blocked while normal YouTube videos return [DetectionStatus.ALLOWED_LONG_FORM].
 * 2. Home-feed Shorts preview shelves inside YouTube do NOT trigger a block (avoiding false exits while browsing).
 * 3. Instagram DMs return [DetectionStatus.DIRECT_MESSAGES_ACTIVE] so optional single friend-shared reels work.
 * 4. Browser detection blocks `/shorts` and `/reels` URLs while explicitly allowing `/watch` video URLs.
 */
object FeedDetector {

    fun detect(platform: Platform, root: NodeSnapshot): DetectionResult {
        val nodes = root.flattenVisible(maxNodes = 180)
        if (nodes.isEmpty()) return DetectionResult(DetectionStatus.NEUTRAL)

        return when (platform) {
            Platform.YOUTUBE_SHORTS -> detectYouTubeShorts(nodes)
            Platform.INSTAGRAM_REELS -> detectInstagramReels(nodes)
            Platform.TIKTOK -> detectTikTok(nodes)
            Platform.FACEBOOK_REELS -> detectByViewIdsOrSelectedLabel(
                nodes,
                PlatformSignatures.facebookReelsIds,
                selectedTabLabels = setOf("reels")
            )
            Platform.SNAPCHAT_SPOTLIGHT -> detectByViewIdsOrSelectedLabel(
                nodes,
                PlatformSignatures.snapchatSpotlightIds,
                selectedTabLabels = setOf("spotlight")
            )
            Platform.REDDIT_WATCH -> detectByViewIdsOrSelectedLabel(
                nodes,
                PlatformSignatures.redditWatchIds,
                selectedTabLabels = setOf("watch")
            )
            Platform.X_VIDEO -> detectByViewIdsOrSelectedLabel(
                nodes,
                PlatformSignatures.xVideoIds,
                selectedTabLabels = emptySet()
            )
            Platform.BROWSER_SHORTS -> detectBrowserShorts(nodes)
        }
    }

    private fun detectYouTubeShorts(nodes: List<NodeSnapshot>): DetectionResult {
        var longFormMatch: String? = null
        var activeShortsTab = false

        for (node in nodes) {
            val id = node.viewId?.lowercase().orEmpty()

            // Highest priority: explicit active Shorts player container
            for (sig in PlatformSignatures.youtubeShortsIds) {
                if (id.contains(sig)) {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "yt_id:$sig")
                }
            }

            // Track normal long-form video player markers
            if (longFormMatch == null) {
                for (safe in PlatformSignatures.youtubeLongFormIds) {
                    if (id.contains(safe)) {
                        longFormMatch = safe
                        break
                    }
                }
            }

            // Secondary fallback: selected bottom-nav "Shorts" tab (only used if no long-form video player is active)
            if (node.isSelected) {
                val label = (node.contentDescription ?: node.text)?.trim()?.lowercase().orEmpty()
                if (label == "shorts") {
                    activeShortsTab = true
                }
            }
        }

        if (longFormMatch != null) {
            return DetectionResult(DetectionStatus.ALLOWED_LONG_FORM, "yt_watch:$longFormMatch")
        }

        if (activeShortsTab) {
            return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "yt_tab:shorts")
        }

        return DetectionResult(DetectionStatus.NEUTRAL)
    }

    private fun detectInstagramReels(nodes: List<NodeSnapshot>): DetectionResult {
        var dmMatch: String? = null
        var reelsTabSelected = false

        for (node in nodes) {
            val id = node.viewId?.lowercase().orEmpty()

            for (sig in PlatformSignatures.instagramReelsIds) {
                if (id.contains(sig)) {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "ig_id:$sig")
                }
            }

            if (dmMatch == null) {
                for (dm in PlatformSignatures.instagramDmIds) {
                    if (id.contains(dm)) {
                        dmMatch = dm
                        break
                    }
                }
            }

            if (node.isSelected) {
                val label = (node.contentDescription ?: node.text)?.trim()?.lowercase().orEmpty()
                if (label == "reels") {
                    reelsTabSelected = true
                }
            }
        }

        if (reelsTabSelected) {
            return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "ig_tab:reels")
        }

        if (dmMatch != null) {
            return DetectionResult(DetectionStatus.DIRECT_MESSAGES_ACTIVE, "ig_dm:$dmMatch")
        }

        return DetectionResult(DetectionStatus.NEUTRAL)
    }

    private fun detectTikTok(nodes: List<NodeSnapshot>): DetectionResult {
        for (node in nodes) {
            val id = node.viewId?.lowercase().orEmpty()
            for (sig in PlatformSignatures.tiktokFeedIds) {
                if (id.contains(sig)) {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "tt_id:$sig")
                }
            }
            if (node.isSelected) {
                val label = (node.contentDescription ?: node.text)?.trim()?.lowercase().orEmpty()
                if (label == "home" || label == "for you" || label == "following") {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "tt_tab:$label")
                }
            }
        }
        // Any visible scrollable feed inside TikTok defaults to short-form feed detection
        if (nodes.any { it.isScrollable }) {
            return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "tt_scrollable_feed")
        }
        return DetectionResult(DetectionStatus.NEUTRAL)
    }

    private fun detectByViewIdsOrSelectedLabel(
        nodes: List<NodeSnapshot>,
        idSignatures: List<String>,
        selectedTabLabels: Set<String>
    ): DetectionResult {
        for (node in nodes) {
            val id = node.viewId?.lowercase().orEmpty()
            for (sig in idSignatures) {
                if (id.contains(sig)) {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "id:$sig")
                }
            }
            if (node.isSelected && selectedTabLabels.isNotEmpty()) {
                val label = (node.contentDescription ?: node.text)?.trim()?.lowercase().orEmpty()
                if (label in selectedTabLabels) {
                    return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "tab:$label")
                }
            }
        }
        return DetectionResult(DetectionStatus.NEUTRAL)
    }

    private fun detectBrowserShorts(nodes: List<NodeSnapshot>): DetectionResult {
        for (node in nodes) {
            val id = node.viewId?.lowercase().orEmpty()
            if (PlatformSignatures.browserUrlBarIds.none { id.contains(it) }) continue

            val rawUrl = (node.text ?: node.contentDescription)?.lowercase().orEmpty()
            if (rawUrl.isBlank()) continue

            if (PlatformSignatures.allowedBrowserUrlFragments.any { rawUrl.contains(it) }) {
                return DetectionResult(DetectionStatus.ALLOWED_LONG_FORM, "browser_watch:$rawUrl")
            }

            val blockedMatch = PlatformSignatures.blockedBrowserUrlFragments.firstOrNull {
                rawUrl.contains(it)
            }
            if (blockedMatch != null) {
                return DetectionResult(DetectionStatus.SHORT_FEED_DETECTED, "browser_url:$blockedMatch")
            }
        }
        return DetectionResult(DetectionStatus.NEUTRAL)
    }
}
