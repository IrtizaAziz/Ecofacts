# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep data classes for Gson serialization
-keepclassmembers class com.ecofacts.app.data.model.** {
    <fields>;
    <init>(...);
}

# Keep Room entities
-keep class com.ecofacts.app.data.model.User { *; }
-keep class com.ecofacts.app.data.model.Transaction { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Generative AI SDK
-keep class com.google.ai.client.generativeai.** { *; }
