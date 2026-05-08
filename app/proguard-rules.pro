# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * { @androidx.room.* <methods>; }

# ML Kit
-keep class com.google.mlkit.** { *; }

# ESC/POS
-keep class com.github.anastaciocintra.** { *; }

# Keep data classes for Room entities
-keepclassmembers class com.bukuwarung.app.data.db.entity.** { *; }
