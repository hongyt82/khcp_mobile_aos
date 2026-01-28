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

########################################
# 1. DataBinding / ViewBinding (필수)
########################################
-keep class **.databinding.*Binding { *; }
-keep class **.viewbinding.* { *; }

-keepclassmembers class * extends androidx.databinding.ViewDataBinding {
    <fields>;
    <methods>;
}

-keep class **.BR { *; }


########################################
# 2. Compose (라이브러리 필수)
########################################
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**


########################################
# 3. Public API (라이브러리 진입점)
########################################
# 외부에서 호출되는 클래스만 지정
-keep class com.daon.pdf_frame.** {
    public *;
}

# Kotlin metadata 유지 (리플렉션 안전)
-keepattributes Kotlin.Metadata


########################################
# 4. Kotlinx Serialization
########################################
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable <fields>;
}

-keepclassmembers class ** {
    @kotlinx.serialization.Serializable <methods>;
}


########################################
# 5. Glide
########################################
-keep class com.bumptech.glide.GeneratedAppGlideModuleImpl
-keep class * extends com.bumptech.glide.module.AppGlideModule
-keep class * extends com.bumptech.glide.module.LibraryGlideModule
-dontwarn com.bumptech.glide.**


########################################
# 6. ML Kit / Code Scanner
########################################
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**


########################################
# 7. pdfbox
########################################
-dontwarn org.apache.pdfbox.**

# OkHttp TLS providers (optional)
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**