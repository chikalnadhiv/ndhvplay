# Obfuscation & shrinking rules for ndhvplay release APK
-repackageclasses 'o'
-allowaccessmodification

# Keep JNA & native bindings
-keep class com.sun.jna.** { *; }
-keepclassmembers class * extends com.sun.jna.** { *; }
-keep interface * extends com.sun.jna.Library { *; }
-keep class com.ndhvplay.app.NdhvplayAndroidBridge { *; }
-keep interface com.ndhvplay.app.NdhvplayNative { *; }
-keep class com.ndhvplay.app.NdhvplayCore** { *; }

# Keep Android entry points & WorkManager
-keep public class com.ndhvplay.app.MainActivity
-keep public class com.ndhvplay.app.PlaybackService
-keep public class com.ndhvplay.app.UpdateCheckWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Strip debug logs in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
}

-dontwarn com.sun.jna.**
-dontwarn java.awt.**
-dontwarn javax.swing.**
