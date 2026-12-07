# PEERS R8 / ProGuard rules for release APK & AAB

# Keep Compose & Kotlin runtime reflection safety
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.**

# Keep Firebase Auth, Firestore & Google Identity / Credential Manager
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

# Keep Room database schemas & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.Dao <methods>;
}

# Keep Google Generative AI (Gemini) SDK
-keep class com.google.ai.client.generativeai.** { *; }
-dontwarn com.google.ai.client.generativeai.**

# Keep Coil image/GIF/SVG loaders
-keep class coil.** { *; }
-keep class coil3.** { *; }
-dontwarn okio.**

# Strip verbose debug logs in Play Store release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
