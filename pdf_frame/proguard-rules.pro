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
# pdf_frame 라이브러리
#################################
-keep class com.daon.pdf_frame.fragment.**
-keep class com.daon.pdf_frame.common.**

#################################
# JSON / Model
#################################
-keep class com.daon.pdf_frame.data.** {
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
-keep class com.daon.pdf_frame.common.DO* { *; }

#################################
# ViewModel
#################################
-keep class com.daon.pdf_frame.** extends androidx.lifecycle.ViewModel

#################################
# Gson / Retrofit
#################################
-keepattributes Signature
-keepattributes *Annotation*

#################################
# DataBinding
#################################
-keep class **.BindingAdapters { *; }
-keepclassmembers class * extends androidx.databinding.ViewDataBinding {
    <fields>;
    <methods>;
}

#################################
# OkHttp TLS (경고 제거)
#################################
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**