# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep step counter service
-keep class com.stepmonitor.app.service.** { *; }

# Keep broadcast receivers
-keep class com.stepmonitor.app.receiver.** { *; }
