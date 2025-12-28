# Add project specific ProGuard rules here.

# Keep Room entities and DAOs
-keep class com.echoesbetween.game.data.local.** { *; }

# Keep model classes
-keep class com.echoesbetween.game.domain.model.** { *; }

# Keep Compose related classes
-keep class androidx.compose.** { *; }

# AdMob
-keep class com.google.android.gms.ads.** { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
