// cpu_features.cpp
// CPU feature detection for Android

#include <jni.h>
#include <string>
#include <android/log.h>

#define LOG_TAG "CPUFeatures"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

// Helper to read /proc/cpuinfo
static std::string readCpuInfo() {
    FILE* fp = fopen("/proc/cpuinfo", "r");
    if (!fp) return "";
    
    char buffer[4096];
    std::string result;
    while (fgets(buffer, sizeof(buffer), fp)) {
        result += buffer;
    }
    fclose(fp);
    return result;
}

// Check if a feature is present in the features string
static bool hasFeature(const std::string& cpuInfo, const char* feature) {
    size_t pos = cpuInfo.find("Features");
    if (pos == std::string::npos) return false;
    
    // Find the end of the Features line
    size_t endPos = cpuInfo.find('\n', pos);
    if (endPos == std::string::npos) endPos = cpuInfo.length();
    
    std::string features = cpuInfo.substr(pos, endPos - pos);
    return features.find(feature) != std::string::npos;
}

extern "C" {

// Check if NEON (SIMD) is supported
JNIEXPORT jboolean JNICALL
Java_com_offlineai_translationhub_core_jni_CpuFeatures_hasNeon(JNIEnv* env, jclass) {
    std::string cpuInfo = readCpuInfo();
    // On ARM64, NEON is called ASIMD
    return hasFeature(cpuInfo, "asimd") || hasFeature(cpuInfo, "neon") ? JNI_TRUE : JNI_FALSE;
}

// Check if FP16 (half-precision float) is supported
JNIEXPORT jboolean JNICALL
Java_com_offlineai_translationhub_core_jni_CpuFeatures_hasFp16(JNIEnv* env, jclass) {
    std::string cpuInfo = readCpuInfo();
    return hasFeature(cpuInfo, "fphp") ? JNI_TRUE : JNI_FALSE;
}

// Check if DOTPROD is supported (for faster matrix multiplication)
JNIEXPORT jboolean JNICALL
Java_com_offlineai_translationhub_core_jni_CpuFeatures_hasDotProd(JNIEnv* env, jclass) {
    std::string cpuInfo = readCpuInfo();
    return hasFeature(cpuInfo, "dotprod") ? JNI_TRUE : JNI_FALSE;
}

// Get CPU hardware name
JNIEXPORT jstring JNICALL
Java_com_offlineai_translationhub_core_jni_CpuFeatures_getHardwareName(JNIEnv* env, jclass) {
    std::string cpuInfo = readCpuInfo();
    size_t pos = cpuInfo.find("Hardware");
    if (pos == std::string::npos) {
        return env->NewStringUTF("Unknown");
    }
    
    size_t colonPos = cpuInfo.find(':', pos);
    if (colonPos == std::string::npos) {
        return env->NewStringUTF("Unknown");
    }
    
    size_t endPos = cpuInfo.find('\n', colonPos);
    if (endPos == std::string::npos) endPos = cpuInfo.length();
    
    std::string hardware = cpuInfo.substr(colonPos + 1, endPos - colonPos - 1);
    // Trim whitespace
    size_t start = hardware.find_first_not_of(" \t");
    if (start == std::string::npos) return env->NewStringUTF("Unknown");
    hardware = hardware.substr(start);
    
    return env->NewStringUTF(hardware.c_str());
}

// Get number of CPU cores
JNIEXPORT jint JNICALL
Java_com_offlineai_translationhub_core_jni_CpuFeatures_getCpuCoreCount(JNIEnv* env, jclass) {
    // Read from sysfs
    int count = 0;
    for (int i = 0; i < 256; i++) {
        char path[64];
        snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d", i);
        FILE* fp = fopen(path, "r");
        if (fp) {
            fclose(fp);
            count++;
        }
    }
    return count > 0 ? count : 1;
}

} // extern "C"
