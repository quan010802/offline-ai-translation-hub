# Add project specific ProGuard rules here.

# Keep native methods
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Keep JNI classes
-keep class com.offlineai.translationhub.core.jni.** { *; }
-keep class com.offlineai.translationhub.engine.** { *; }

# Keep model config classes
-keep class com.offlineai.translationhub.core.model.** { *; }

# Keep AI interfaces
-keep class com.offlineai.translationhub.core.ai.** { *; }

# Keep hardware profiler
-keep class com.offlineai.translationhub.core.hardware.** { *; }

# Keep engine manager
-keep class com.offlineai.translationhub.core.engine.** { *; }

# ONNX Runtime
-keep class ai.onnxruntime.** { *; }
-keep class com.microsoft.onnxruntime.** { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
