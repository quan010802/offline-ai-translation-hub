// whisper_jni.cpp
// JNI bindings for Whisper.cpp (Speech-to-Text)

#include <jni.h>
#include <string>
#include <vector>
#include <android/log.h>

// #include "whisper.h"  // Uncomment when whisper.cpp is available

#define LOG_TAG "WhisperJNI"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Opaque pointer to whisper context
struct WhisperContext {
    void* context = nullptr;
    std::string modelPath;
    std::string language;
    bool isLoaded = false;
};

extern "C" {

// Initialize whisper model
JNIEXPORT jlong JNICALL
Java_com_offlineai_translationhub_engine_WhisperCppEngine_nativeInit(
    JNIEnv* env,
    jobject /* this */,
    jstring modelPath,
    jstring language) {
    
    const char* cModelPath = env->GetStringUTFChars(modelPath, nullptr);
    const char* cLanguage = env->GetStringUTFChars(language, nullptr);
    
    LOGD("Initializing whisper with model: %s, language: %s", cModelPath, cLanguage);
    
    auto* ctx = new WhisperContext();
    ctx->modelPath = cModelPath;
    ctx->language = cLanguage;
    
    // TODO: Initialize whisper.cpp context
    // ctx->context = whisper_init_from_file_with_params(cModelPath, params);
    // ctx->isLoaded = (ctx->context != nullptr);
    
    env->ReleaseStringUTFChars(modelPath, cModelPath);
    env->ReleaseStringUTFChars(language, cLanguage);
    
    LOGD("Whisper context created: %p", ctx);
    return reinterpret_cast<jlong>(ctx);
}

// Process audio data
JNIEXPORT jstring JNICALL
Java_com_offlineai_translationhub_engine_WhisperCppEngine_nativeProcessAudio(
    JNIEnv* env,
    jobject /* this */,
    jlong contextPtr,
    jfloatArray audioData,
    jint sampleCount) {
    
    auto* ctx = reinterpret_cast<WhisperContext*>(contextPtr);
    if (!ctx || !ctx->isLoaded) {
        LOGE("Whisper context not initialized");
        return env->NewStringUTF("");
    }
    
    // Get audio data
    jfloat* audio = env->GetFloatArrayElements(audioData, nullptr);
    
    // TODO: Process audio with whisper
    // whisper_full_params params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
    // whisper_full(ctx->context, params, audio, sampleCount);
    // const char* text = whisper_full_get_segment_text(ctx->context, 0);
    
    const char* resultText = "";  // Placeholder
    
    env->ReleaseFloatArrayElements(audioData, audio, JNI_ABORT);
    
    return env->NewStringUTF(resultText);
}

// Release whisper context
JNIEXPORT void JNICALL
Java_com_offlineai_translationhub_engine_WhisperCppEngine_nativeRelease(
    JNIEnv* env,
    jobject /* this */,
    jlong contextPtr) {
    
    auto* ctx = reinterpret_cast<WhisperContext*>(contextPtr);
    if (ctx) {
        LOGD("Releasing whisper context: %p", ctx);
        
        // TODO: whisper_free(ctx->context);
        
        delete ctx;
    }
}

// Check if model is loaded
JNIEXPORT jboolean JNICALL
Java_com_offlineai_translationhub_engine_WhisperCppEngine_nativeIsLoaded(
    JNIEnv* env,
    jobject /* this */,
    jlong contextPtr) {
    
    auto* ctx = reinterpret_cast<WhisperContext*>(contextPtr);
    return ctx && ctx->isLoaded ? JNI_TRUE : JNI_FALSE;
}

} // extern "C"
