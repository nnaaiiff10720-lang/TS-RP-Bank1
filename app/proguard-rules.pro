# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.tsrp.bank.**$$serializer { *; }
-keepclassmembers class com.tsrp.bank.** {
    *** Companion;
}
-keepclasseswithmembers class com.tsrp.bank.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit
-keepattributes Signature, Exceptions
-keep class retrofit2.** { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Hilt
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.* { *; }

# Room
-keep class androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase

# Compose
-keep class androidx.compose.** { *; }