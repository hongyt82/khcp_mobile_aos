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
-keep class com.daon.pdf_frame.common.DO*

#################################
# ViewModel
#################################
-keep class com.daon.pdf_frame.** extends androidx.lifecycle.ViewModel

#################################
# 제네릭 정보 유지
#################################
-keepattributes Signature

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