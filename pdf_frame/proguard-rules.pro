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
# 1. 기본 최적화 안정화
########################################
-dontoptimize
-dontpreverify


########################################
# 2. Kotlin / Coroutines
########################################
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**

-keep class kotlin.Metadata { *; }


########################################
# 3. Compose 내부 안정화
########################################
-dontwarn androidx.compose.**


########################################
# 4. DataBinding 내부
########################################
-dontwarn androidx.databinding.**
-dontwarn android.databinding.**


########################################
# 5. Reflection 사용 코드 보호
########################################
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}


########################################
# 6. Glide 내부
########################################
-dontwarn com.bumptech.glide.**


########################################
# 7. Crashlytics buildtools (있다면)
########################################
# ※ runtime dependency로 쓰지 않는 게 정답
-dontwarn com.google.firebase.crashlytics.buildtools.**


########################################
# 8. Apache / Log 관련 (pdfbox, commons)
########################################
-dontwarn org.apache.**
-dontwarn javax.**
-dontwarn org.ietf.jgss.**