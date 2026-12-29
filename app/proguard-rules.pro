# Release-сборка сжимает код. Room, Media3 и Compose несут свои правила.
# Здесь остаются точки входа приложения и сущности базы.

-keep class com.pasa.musicplayer.PasaMusicApp { *; }
-keep class com.pasa.musicplayer.MainActivity { *; }
-keep class com.pasa.musicplayer.playback.PlaybackService { *; }
-keep class com.pasa.musicplayer.data.** { *; }

-keepclassmembers class * {
    @androidx.room.* <methods>;
}

-dontwarn org.jetbrains.annotations.**
