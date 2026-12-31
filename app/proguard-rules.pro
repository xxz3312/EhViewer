-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

-keepclassmembers,allowobfuscation class com.hippo.ehviewer.coil.AnimatedWebPDrawable {
    java.nio.ByteBuffer source;
}

# Ktor logger
-dontwarn org.slf4j.impl.StaticLoggerBinder

# https://issuetracker.google.com/222232895
-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.Sidecar*

-keepattributes LineNumberTable

-allowaccessmodification
-repackageclasses

# Android SDK 37 removed legacy FingerprintManager from android.jar. It is
# still required by AndroidX Biometric's legacy path on older Android versions.
# Keep the existing API 23-compatible dependencies and backport the targeted
# consumer-rule fix for b/516212633 to Core 1.17's callback implementation.
-dontwarn android.hardware.fingerprint.FingerprintManager
-dontwarn android.hardware.fingerprint.FingerprintManager$*

# R8 cannot infer the framework callback overrides from SDK 37's stubs.
# Preserve the callback and its method names; do not optimize away the shim.
-keep,allowobfuscation class androidx.core.hardware.fingerprint.FingerprintManagerCompat$1 {
    *;
}
-keep,allowobfuscation class androidx.core.hardware.fingerprint.FingerprintManagerCompat$Api23Impl {
    *;
}
-keepclassmembers class androidx.core.hardware.fingerprint.FingerprintManagerCompat$1 {
    public void onAuthentication*(...);
}
