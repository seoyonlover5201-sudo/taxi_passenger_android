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

-keep class com.mapbox.** { *; }
-keep class com.mapbox.maps.module.* { *; }

-dontwarn com.google.auto.value.AutoValue$Builder
-dontwarn com.google.auto.value.AutoValue
-dontwarn com.mapbox.annotation.MapboxExperimental
-dontwarn com.mapbox.auto.value.gson.SerializableJsonElement

-dontwarn sun.misc.**
-keepattributes *Annotation*
-keep class io.reactivex.** { *; }
-keep interface io.reactivex.** { *; }
-keep class io.reactivex.android.** { *; }
-keep class com.google.code.gson.** { *; }
-keep class kr.co.telecons.mapsdk.** {*;}
