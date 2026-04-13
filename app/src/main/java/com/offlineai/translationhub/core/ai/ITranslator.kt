package com.offlineai.translationhub.core.ai

/**
 * Interface cho module Translation (Dịch thuật)
 * Strategy Pattern - cho phép thay thế các engine khác nhau (ONNX MarianMT, NLLB, v.v.)
 */
interface ITranslator {
    
    /**
     * Trạng thái của translator
     */
    val isInitialized: Boolean
    val sourceLanguage: String?
    val targetLanguage: String?
    
    /**
     * Khởi tạo engine với model path
     * @param modelPath Đường dẫn đến thư mục chứa model ONNX
     * @param sourceLang Mã ngôn ngữ nguồn (vi, en, zh, v.v.)
     * @param targetLang Mã ngôn ngữ đích
     */
    suspend fun initialize(modelPath: String, sourceLang: String, targetLang: String): Result<Unit>
    
    /**
     * Dịch một đoạn văn bản
     * @param text Văn bản cần dịch
     * @return Kết quả dịch
     */
    suspend fun translate(text: String): Result<TranslationResult>
    
    /**
     * Dịch nhiều đoạn văn bản (batch)
     * @param texts Danh sách văn bản cần dịch
     * @return Danh sách kết quả dịch
     */
    suspend fun translateBatch(texts: List<String>): Result<List<TranslationResult>>
    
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
    
    /**
     * Chuyển đổi ngôn ngữ (swap source/target)
     */
    suspend fun swapLanguages(): Result<Unit>
}

/**
 * Kết quả dịch thuật
 */
data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val confidence: Float = 1.0f,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Cặp ngôn ngữ được hỗ trợ
 */
data class LanguagePair(
    val source: String,
    val target: String
) {
    fun reverse(): LanguagePair = LanguagePair(target, source)
    
    override fun toString(): String = "${source}_${target}"
    
    companion object {
        fun fromString(pair: String): LanguagePair {
            val parts = pair.split("_")
            require(parts.size == 2) { "Invalid language pair format: $pair" }
            return LanguagePair(parts[0], parts[1])
        }
    }
}

/**
 * Factory để tạo ITranslator
 */
interface ITranslatorFactory {
    fun createMarianTranslator(): ITranslator
    fun createNLLBTranslator(): ITranslator
}
