package com.stopscroll.app.core.detection

/**
 * Curated view-ID signatures & URL patterns for major short-form video platforms.
 * Regular video players (e.g. YouTube watch_player) are explicitly allowlisted so normal videos
 * are NEVER blocked.
 */
object PlatformSignatures {

    // YouTube Shorts — active Shorts player view IDs (NOT home feed Shorts preview shelves)
    val youtubeShortsIds = listOf(
        "reel_player_page_container",
        "reel_watch_fragment_root",
        "reel_recycler",
        "reel_player_overlay_container",
        "reel_time_bar",
        "reel_progress_bar",
        "shorts_player",
        "shorts_video_player",
        "shorts_overlay"
    )

    // YouTube Regular Video Player — explicit allowlist
    val youtubeLongFormIds = listOf(
        "watch_player",
        "next_gen_watch",
        "watch_while_time_bar_view",
        "watch_panel",
        "engagement_panel_wrapper"
    )

    // Instagram Reels — active Reels viewer
    val instagramReelsIds = listOf(
        "clips_viewer_view_pager",
        "clips_video_container",
        "clips_media_component",
        "clips_viewer_container",
        "clips_swipe_refresh_container",
        "reel_watch_fragment"
    )

    // Instagram Direct Messages (for optional single friend-shared reel allowance)
    val instagramDmIds = listOf(
        "direct_thread",
        "direct_inbox",
        "row_thread_composer",
        "thread_fragment"
    )

    // Instagram non-reel allowlist (helps avoid false positives)
    val instagramSafeIds = listOf(
        "feed_tab",
        "search_tab",
        "profile_tab"
    )

    // TikTok — entire vertical video feed
    val tiktokFeedIds = listOf(
        "video_container",
        "viewpager",
        "aweme",
        "feed_list"
    )

    // Facebook Reels
    val facebookReelsIds = listOf(
        "reels_viewer",
        "fb_shorts_viewer",
        "shorts_viewer",
        "video_home_root",
        "reel_viewer_root"
    )

    // Snapchat Spotlight
    val snapchatSpotlightIds = listOf(
        "spotlight_feed",
        "spotlight_player",
        "spotlight_container",
        "spotlight_tab"
    )

    // Reddit Watch (vertical short video player)
    val redditWatchIds = listOf(
        "watch_feed",
        "video_player_pager",
        "media_pager"
    )

    // X / Twitter immersive vertical video
    val xVideoIds = listOf(
        "immersive_media_viewer",
        "video_carousel",
        "vertical_video_player"
    )

    // Browser URL bar resource IDs
    val browserUrlBarIds = listOf(
        "url_bar",
        "mozac_browser_toolbar_url_view",
        "location_bar_text",
        "search_box_text"
    )

    // Browser short-video URL fragments (never matches youtube.com/watch)
    val blockedBrowserUrlFragments = listOf(
        "youtube.com/shorts",
        "youtu.be/shorts",
        "instagram.com/reels",
        "instagram.com/reel/",
        "tiktok.com/@",
        "tiktok.com/foryou",
        "facebook.com/reel"
    )

    // Explicitly allowed browser URL fragments
    val allowedBrowserUrlFragments = listOf(
        "youtube.com/watch",
        "m.youtube.com/watch"
    )
}
