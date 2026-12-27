# Production R8 / ProGuard rules for متجر الفشن (Al-Fashn Store)
# Note: Firebase, Play Services, Room, OkHttp, Retrofit, Moshi, Coil, and Credential Manager
# ship official consumer ProGuard rules inside their AARs. Only project DTOs and dynamic
# reflection targets are kept explicitly below to keep R8 fast and the Release binary small.

# Preserve readable stack traces for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve generic signatures, annotations, and inner classes required by Firebase/Moshi/Room/Coroutines
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,Exceptions

# Keep all @Keep annotated classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep Firestore & Cloud data models (used via reflection in toObjects / toObject)
-keep class com.example.data.cloud.** { *; }
-keep class com.example.data.model.** { *; }
-keep class com.example.data.local.*Entity { *; }

# Firebase Firestore annotations & serialization
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.Exclude <fields>;
    @com.google.firebase.firestore.Exclude <methods>;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }

# Keep Firebase / Play Services entry points that may be checked reflectively
-keep class com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory { *; }
-keep class com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory { *; }
-dontwarn com.google.android.gms.internal.recaptchabase.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Jetpack Credential Manager & Google Sign-In ID Token
-keep class androidx.credentials.playservices.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# Room database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# OkHttp / Retrofit / Moshi (Telegram Worker HTTP client)
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn com.squareup.moshi.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Coil image loader
-dontwarn coil.**

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
