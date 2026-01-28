########################################
# 외부 공개 API (data / enum / object)
########################################
-keep class com.daon.pdf_frame.data.** {
    *;
}

########################################
# Kotlin top-level / extension functions
########################################
-keep class com.daon.pdf_frame.data.*Kt { *; }

########################################
# Fragment (앱에서 직접 참조)
########################################
-keep class com.daon.pdf_frame.fragment.** {
    *;
}

########################################
# enum 보호
########################################
-keepclassmembers enum com.daon.pdf_frame.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

########################################
# ViewModel / coroutine / serialization 안정화
########################################
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations

# ViewBinding / DataBinding 절대 제거 금지
-keep class **.databinding.** { *; }
-keep class **.BR { *; }

# layout 기반 Binding 클래스
-keep class com.daon.pdf_frame.databinding.** { *; }

# Binding inflate 메서드 유지
-keepclassmembers class ** {
    public static ** inflate(...);
    public static ** bind(...);
}