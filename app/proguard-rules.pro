# Keep Retrofit / Gson request & response models
# (Adjust package names if your DTOs live in a different subpackage)
-keep class com.kiranamate.app.**$* { *; }
-keep class * implements java.io.Serializable { *; }
-keepclassmembers class com.kiranamate.app.** {
    @com.google.gson.annotations.SerializedName <fields>;
}

# If your API DTOs don't all have @SerializedName, keep your data/network models explicitly:
-keep class com.kiranamate.app.network.** { *; }
-keep class com.kiranamate.app.auth.** { *; }
-keep class com.kiranamate.app.group.** { *; }
-keep class com.kiranamate.app.item.** { *; }

# Gson generic type signatures
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*

# Keep Kotlin Metadata (needed for Gson/reflection & Hilt)
-keep class kotlin.Metadata { *; }

# Remove debug Log calls in release builds (optional)
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}