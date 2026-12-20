# Keep Room entities & generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep Accessibility & Tile Services
-keep class com.stopscroll.app.service.StopScrollAccessibilityService { *; }
-keep class com.stopscroll.app.service.StopScrollTileService { *; }
