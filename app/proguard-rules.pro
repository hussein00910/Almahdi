# jsoup keeps no reflection-only entry points we rely on, but its optional
# modules reference classes that are absent on Android.
-dontwarn org.jsoup.**
-keep class org.jsoup.** { *; }
