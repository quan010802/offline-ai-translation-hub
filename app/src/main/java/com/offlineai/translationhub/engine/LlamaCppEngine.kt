package com.offlineai.translationhub.engine

/**
 * Kotlin wrapper cho Llama.cpp engine
 * Quản lý native context và cung cấp interface an toàn
 */
class LlamaCppEngine {
    
    private var nativeContext: Long = 0L
    private var isInitialized = false
    
    companion object {
        init {
            System.loadLibrary("offlineai_native")
        }
    }
    
    /**
     * Khởi tạo llama model
     * @param modelPath Đường dẫn đến file model
     * @param maxContextLength Độ dài context tối đa
     */
    fun initialize(modelPath: String, maxContextLength: Int = 2048): Result<Unit> {
        return try {
            nativeContext = nativeInit(modelPath, maxContextLength)
            isInitialized = nativeContext != 0L
            if (isInitialized) Result.success(Unit)
            else Result.failure(Exception("Failed to initialize Llama model"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Sinh văn bản từ prompt
     * @param prompt Prompt đầu vào
     * @param maxTokens Số token tối đa sinh ra
     * @param temperature Nhiệt độ sinh (0.0-1.0)
     * @return Văn bản đã sinh
     */
    fun generateText(prompt: String, maxTokens: Int = 256, temperature: Float = 0.7f): Result<String> {
        if (!isInitialized) {
            return Result.failure(IllegalStateException("Engine not initialized"))
        }
        return try {
            val text = nativeGenerateText(nativeContext, prompt, maxTokens, temperature)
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
    private external fun nativeInit(modelPath: String, maxContextLength: Int): Long
    private external fun nativeGenerateText(contextPtr: Long, prompt: String, maxTokens: Int, temperature: Float): String
    private external fun nativeRelease(contextPtr: Long)
    private external fun nativeIsLoaded(contextPtr: Long): Boolean
    
    protected fun finalize() {
        release()
    }
}
