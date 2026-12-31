# ==============================================================================
# Kiranamate ProGuard / R8 Rules
# ==============================================================================

# Preserve line numbers and source file names for readable crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve generic signatures, annotations, and inner-class metadata
# (Required by Retrofit, Gson, Hilt, and Kotlin reflection)
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep Kotlin Metadata (needed for Gson, Hilt, and Kotlin reflection)
-keep class kotlin.Metadata { *; }

# ==============================================================================
# App Models, DTOs & Retrofit API Interfaces
# ==============================================================================

# Keep all DTOs across auth, item, group, and groupItemList (including nested classes & enums)
-keep class com.kiranamate.app.**.remote.dto.** { *; }
-keep class com.kiranamate.app.**.model.** { *; }

# Keep fields annotated with @SerializedName anywhere in the app
-keepclassmembers class com.kiranamate.app.** {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep enum values()/valueOf() for Gson serialization/deserialization
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Retrofit service interfaces and their methods
-keep,allowobfuscation,allowshrinking interface com.kiranamate.app.auth.data.remote.KiranaAuthApi { *; }
-keep,allowobfuscation,allowshrinking interface com.kiranamate.app.item.data.remote.ItemApi { *; }
-keep,allowobfuscation,allowshrinking interface com.kiranamate.app.group.data.GroupApi { *; }
-keep,allowobfuscation,allowshrinking interface com.kiranamate.app.groupItemList.data.remote.GroupItemApi { *; }

# Keep Parcelable & Serializable classes
-keep class * implements java.io.Serializable { *; }
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ==============================================================================
# Retrofit & OkHttp
# ==============================================================================

-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

# ==============================================================================
# Gson
# ==============================================================================

-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# ==============================================================================
# Google Credential Manager & Google Sign-In
# ==============================================================================

-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# ==============================================================================
# Kotlin Coroutines
# ==============================================================================

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# ==============================================================================
# Strip Debug Logs in Release Builds
# ==============================================================================

-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
