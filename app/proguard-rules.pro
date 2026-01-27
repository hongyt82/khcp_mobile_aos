# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

#################################
# Kotlin
#################################
-dontwarn kotlin.**
-dontwarn kotlinx.**

#################################
# JSON / Model
#################################
-keep class com.procedure.mobile.apiTest.api.** {
    <fields>;
    <init>(...);
}

-keep class com.procedure.mobile.network.** {
    <fields>;
    <init>(...);
}

-keep class com.procedure.mobile.psTest.api.** {
    <fields>;
    <init>(...);
}

#################################
# Enum (OXState, OXButtonType)
#################################
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

#################################
# Custom View / Control
#################################
-keep class com.procedure.mobile.common.DO*
-keep class com.procedure.mobile.common.PS*

#################################
# ViewModel
#################################
-keep class com.procedure.mobile.** extends androidx.lifecycle.ViewModel

#################################
# Gson / Retrofit
#################################
-keepattributes Signature
-keepattributes *Annotation*

-keep interface retrofit2.http.* { *; }
-keep class * {
    @retrofit2.http.* <methods>;
}