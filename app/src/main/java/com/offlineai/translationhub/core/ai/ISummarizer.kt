package com.offlineai.translationhub.core.ai

/**
 * Interface cho module Summarization (Tóm tắt văn bản)
 * Strategy Pattern - cho phép thay thế các LLM engine khác nhau (Qwen, Llama, v.v.)
 */
interface ISummarizer {
    
    /**
     * Trạng thái của summarizer
     */
    val isInitialized: Boolean
    val isProcessing: Boolean
    
    /**
     * Khởi tạo engine với model path
     * @param modelPath Đường dẫn đến file model (.gguf)
     * @param maxContextLength Độ dài context tối đa (tokens)
     */
    suspend fun initialize(modelPath: String, maxContextLength: Int = 2048): Result<Unit>
    
    /**
     * Tóm tắt một đoạn văn bản
     * @param text Văn bản cần tóm tắt
     * @param maxLength Độ dài tối đa của bản tóm tắt (từ)
     * @param language Ngôn ngữ đầu ra (mặc định theo văn bản gốc)
     * @return Kết quả tóm tắt
     */
    suspend fun summarize(
        text: String,
        maxLength: Int = 100,
        language: String = "auto"
    ): Result<SummaryResult>
    
    /**
     * Trích xuất các ý chính từ văn bản
     * @param text Văn bản cần trích xuất
     * @param maxPoints Số lượng ý chính tối đa
     * @return Danh sách các ý chính
     */
    suspend fun extractKeyPoints(
        text: String,
        maxPoints: Int = 5
    ): Result<List<String>>
    
    /**
     * Giải phóng tài nguyên - BẮT BUỘC gọi để tránh OOM
     */
    fun release()
    
    /**
     * Kiểm tra xem model có sẵn sàng không
     */
    fun isModelLoaded(): Boolean
    
    /**
     * Ước lượng bộ nhớ cần thiết cho model (bytes)
     */
    fun estimateMemoryUsage(modelPath: String): Long
}

/**
 * Kết quả tóm tắt
 */
data class SummaryResult(
    val originalText: String,
    val summary: String,
    val keyPoints: List<String> = emptyList(),
    val compressionRatio: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Tính tỉ lệ nén (original length / summary length)
     */
    fun calculateCompressionRatio(): Float {
        if (summary.isEmpty()) return 0f
        return originalText.length.toFloat() / summary.length.toFloat()
    }
}

/**
 * Factory để tạo ISummarizer
 */
interface ISummarizerFactory {
    fun createQwenSummarizer(): ISummarizer
    fun createLlamaSummarizer(): ISummarizer
}
