# ==========================================
# EzanVaktiApp Release ProGuard / R8 Rules
# ==========================================

# Keep Kotlinx Serialization models & generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.turkoglu.ezanvaktiapp.**$$serializer { *; }
-keepclassmembers class com.turkoglu.ezanvaktiapp.** {
    *** Companion;
}
-keepclasseswithmembers class com.turkoglu.ezanvaktiapp.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room Database & generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep Ktor / OkHttp
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.slf4j.**
-dontwarn javax.annotation.**

# Keep Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Keep Koin
-keep class org.koin.** { *; }
