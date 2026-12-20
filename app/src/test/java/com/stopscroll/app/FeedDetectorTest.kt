package com.stopscroll.app

import com.stopscroll.app.core.detection.DetectionStatus
import com.stopscroll.app.core.detection.FeedDetector
import com.stopscroll.app.core.detection.NodeSnapshot
import com.stopscroll.app.data.model.Platform
import org.junit.Assert.assertEquals
import org.junit.Test

class FeedDetectorTest {

    @Test
    fun youtubeRegularVideo_isExplicitlyAllowed() {
        val root = NodeSnapshot(
            viewId = "com.google.android.youtube:id/root",
            children = listOf(
                NodeSnapshot(viewId = "com.google.android.youtube:id/watch_player"),
                NodeSnapshot(viewId = "com.google.android.youtube:id/watch_while_time_bar_view")
            )
        )
        val result = FeedDetector.detect(Platform.YOUTUBE_SHORTS, root)
        assertEquals(DetectionStatus.ALLOWED_LONG_FORM, result.status)
    }

    @Test
    fun youtubeShortsPlayer_isBlocked() {
        val root = NodeSnapshot(
            viewId = "com.google.android.youtube:id/root",
            children = listOf(
                NodeSnapshot(viewId = "com.google.android.youtube:id/reel_player_page_container"),
                NodeSnapshot(viewId = "com.google.android.youtube:id/reel_recycler")
            )
        )
        val result = FeedDetector.detect(Platform.YOUTUBE_SHORTS, root)
        assertEquals(DetectionStatus.SHORT_FEED_DETECTED, result.status)
    }

    @Test
    fun youtubeShortsSelectedTab_isBlockedWhenNoWatchPlayer() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(contentDescription = "Home", isSelected = false),
                NodeSnapshot(contentDescription = "Shorts", isSelected = true)
            )
        )
        val result = FeedDetector.detect(Platform.YOUTUBE_SHORTS, root)
        assertEquals(DetectionStatus.SHORT_FEED_DETECTED, result.status)
    }

    @Test
    fun youtubeHomeFeed_isNeutral_doesNotBlock() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(viewId = "com.google.android.youtube:id/results"),
                NodeSnapshot(contentDescription = "Home", isSelected = true),
                NodeSnapshot(contentDescription = "Shorts", isSelected = false)
            )
        )
        val result = FeedDetector.detect(Platform.YOUTUBE_SHORTS, root)
        assertEquals(DetectionStatus.NEUTRAL, result.status)
    }

    @Test
    fun instagramReels_isBlocked() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(viewId = "com.instagram.android:id/clips_viewer_view_pager")
            )
        )
        val result = FeedDetector.detect(Platform.INSTAGRAM_REELS, root)
        assertEquals(DetectionStatus.SHORT_FEED_DETECTED, result.status)
    }

    @Test
    fun instagramDirectMessages_returnsDmActive() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(viewId = "com.instagram.android:id/direct_thread"),
                NodeSnapshot(viewId = "com.instagram.android:id/row_thread_composer")
            )
        )
        val result = FeedDetector.detect(Platform.INSTAGRAM_REELS, root)
        assertEquals(DetectionStatus.DIRECT_MESSAGES_ACTIVE, result.status)
    }

    @Test
    fun browserYoutubeWatchUrl_isAllowed() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(
                    viewId = "com.android.chrome:id/url_bar",
                    text = "https://m.youtube.com/watch?v=dQw4w9WgXcQ"
                )
            )
        )
        val result = FeedDetector.detect(Platform.BROWSER_SHORTS, root)
        assertEquals(DetectionStatus.ALLOWED_LONG_FORM, result.status)
    }

    @Test
    fun browserYoutubeShortsUrl_isBlocked() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(
                    viewId = "com.android.chrome:id/url_bar",
                    text = "https://m.youtube.com/shorts/abc123"
                )
            )
        )
        val result = FeedDetector.detect(Platform.BROWSER_SHORTS, root)
        assertEquals(DetectionStatus.SHORT_FEED_DETECTED, result.status)
    }

    @Test
    fun browserInstagramReelsUrl_isBlocked() {
        val root = NodeSnapshot(
            children = listOf(
                NodeSnapshot(
                    viewId = "com.brave.browser:id/url_bar",
                    text = "https://www.instagram.com/reels/xyz/"
                )
            )
        )
        val result = FeedDetector.detect(Platform.BROWSER_SHORTS, root)
        assertEquals(DetectionStatus.SHORT_FEED_DETECTED, result.status)
    }
}
