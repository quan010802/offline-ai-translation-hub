package com.offlineai.translationhub.core.ai

import kotlinx.coroutines.flow.Flow

/**
 * Interface cho module Speech-to-Text (STT)
 * Strategy Pattern - cho phép thay thế các engine khác nhau (Whisper, Android Speech, v.v.)
 */
interface ISpeechRecognizer {
    
    /**
     * Trạng thái của recognizer
     */
    val isInitialized: Boolean
    val isListening: Boolean
    
    /**
     * Khởi tạo engine với model path
     * @param modelPath Đường dẫn đến file model (.gguf, .bin)
     * @param languageCode Mã ngôn ngữ (vi, en, zh, v.v.)
     */
    suspend fun initialize(modelPath: String, languageCode: String = "auto"): Result<Unit>
    
    /**
     * Bắt đầu nghe và trả về stream kết quả
     * @return Flow chứa các đoạn text được nhận diện theo thời gian thực
     */
    fun startListening(): Flow<SpeechResult>
    
    /**
     * Dừng nghe
     */
    fun stopListening()
    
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
 * Kết quả nhận diện giọng nói
 */
data class SpeechResult(
    val text: String,
    val confidence: Float,
    val isFinal: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Factory để tạo ISpeechRecognizer
 */
interface ISpeechRecognizerFactory {
    fun createWhisperRecognizer(): ISpeechRecognizer
    fun createAndroidSpeechRecognizer(): ISpeechRecognizer
}
