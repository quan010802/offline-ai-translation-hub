// jni_interface.cpp
// JNI entry point cho Offline AI Translation Hub

#include <jni.h>
#include <string>
#include <android/log.h>

#define LOG_TAG "OfflineAI_JNI"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C" {

// JNI_OnLoad - Called when the library is loaded
JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved) {
    (void)reserved;
    LOGD("JNI_OnLoad called");
    return JNI_VERSION_1_6;
}

// JNI_OnUnload - Called when the library is unloaded
JNIEXPORT void JNICALL JNI_OnUnload(JavaVM* vm, void* reserved) {
    (void)reserved;
    LOGD("JNI_OnUnload called - cleaning up resources");
}

// Native method to get library version
JNIEXPORT jstring JNICALL
Java_com_offlineai_translationhub_core_jni_OfflineAILib_getVersion(
    JNIEnv* env,
    jobject /* this */) {
    return env->NewStringUTF("1.0.0");
}

// Native method to check CPU features
JNIEXPORT jboolean JNICALL
Java_com_offlineai_translationhub_core_jni_OfflineAILib_hasNeonSupport(
    JNIEnv* env,
    jobject /* this */) {
    // On ARM64, NEON (ASIMD) is always available
    // On ARM32, we would need to check
    return JNI_TRUE;
}

} // extern "C"
