package com.offlineai.translationhub.core.jni

/**
 * Kotlin wrapper cho JNI native library
 * Cung cấp interface an toàn hơn cho phần Kotlin gọi native code
 */
object OfflineAILib {
    
    init {
        System.loadLibrary("offlineai_native")
    }
    
    /**
     * Lấy version của native library
     */
    external fun getVersion(): String
    
    /**
     * Kiểm tra CPU có hỗ trợ NEON không
     */
    external fun hasNeonSupport(): Boolean
}
