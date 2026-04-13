package com.offlineai.translationhub.engine

/**
 * Kotlin wrapper cho Whisper.cpp engine
 * Quản lý native context và cung cấp interface an toàn
 */
class WhisperCppEngine {
    
    private var nativeContext: Long = 0L
    private var isInitialized = false
    
    companion object {
        init {
            System.loadLibrary("offlineai_native")
        }
    }
    
    /**
     * Khởi tạo whisper model
     * @param modelPath Đường dẫn đến file model
     * @param language Mã ngôn ngữ
     */
    fun initialize(modelPath: String, language: String = "auto"): Result<Unit> {
        return try {
            nativeContext = nativeInit(modelPath, language)
            isInitialized = nativeContext != 0L
            if (isInitialized) Result.success(Unit)
            else Result.failure(Exception("Failed to initialize Whisper model"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Xử lý audio data
     * @param audioData Dữ liệu audio (PCM float32, 16kHz)
     * @param sampleCount Số lượng samples
     * @return Text đã nhận diện
     */
    fun processAudio(audioData: FloatArray, sampleCount: Int): Result<String> {
        if (!isInitialized) {
            return Result.failure(IllegalStateException("Engine not initialized"))
        }
        return try {
            val text = nativeProcessAudio(nativeContext, audioData, sampleCount)
            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Giải phóng tài nguyên
     */
    fun release() {
        if (nativeContext != 0L) {
            nativeRelease(nativeContext)
            nativeContext = 0L
            isInitialized = false
        }
    }
    
    /**
     * Kiểm tra model đã nạp chưa
     */
    fun isLoaded(): Boolean {
        return nativeContext != 0L && nativeIsLoaded(nativeContext)
    }
    
    // Native methods
    private external fun nativeInit(modelPath: String, language: String): Long
    private external fun nativeProcessAudio(contextPtr: Long, audioData: FloatArray, sampleCount: Int): String
    private external fun nativeRelease(contextPtr: Long)
    private external fun nativeIsLoaded(contextPtr: Long): Boolean
    
    protected fun finalize() {
        release()
    }
}
