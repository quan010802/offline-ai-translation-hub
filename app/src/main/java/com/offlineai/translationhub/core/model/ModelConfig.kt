package com.offlineai.translationhub.core.model

/**
 * Cấu hình cho một model AI
 * Chứa thông tin về model, đường dẫn, kích thước, và các tham số liên quan
 */
data class ModelConfig(
    val id: String,
    val name: String,
    val type: ModelType,
    val format: ModelFormat,
    val sizeBytes: Long,
    val description: String = "",
    val language: String? = null,
    val languagePair: LanguagePairInfo? = null,
    val downloadUrl: String? = null,
    val huggingFaceRepo: String? = null,
    val huggingFaceFilename: String? = null,
    val checksum: String? = null,
    val estimatedMemoryBytes: Long = sizeBytes * 2, // Ước lượng RAM cần khi chạy
    val minRamRequired: Long = sizeBytes * 2,
    val isDefault: Boolean = false,
    val tags: List<String> = emptyList()
) {
    val sizeFormatted: String
        get() = formatBytes(sizeBytes)
    
    val estimatedMemoryFormatted: String
        get() = formatBytes(estimatedMemoryBytes)
    
    val minRamFormatted: String
        get() = formatBytes(minRamRequired)
    
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024 * 1024 -> String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024L * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024))
            bytes >= 1024 -> String.format("%.2f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
}

/**
 * Loại model
 */
enum class ModelType {
    STT,            // Speech-to-Text (Whisper)
    TRANSLATION,    // Dịch thuật (MarianMT, NLLB)
    LLM,            // Large Language Model (Qwen, Llama)
    OCR             // OCR (đã có ML Kit, nhưng vẫn để để mở rộng)
}

/**
 * Định dạng model file
 */
enum class ModelFormat {
    GGUF,           // llama.cpp / whisper.cpp
    ONNX,           // ONNX Runtime
    BIN,            // Binary format cũ
    GGML,           // GGML format cũ
    TFLITE          // TensorFlow Lite
}

/**
 * Thông tin cặp ngôn ngữ
 */
data class LanguagePairInfo(
    val sourceLanguage: String,
    val targetLanguage: String,
    val sourceName: String,
    val targetName: String
) {
    override fun toString(): String = "$sourceLanguage -> $targetLanguage"
}

/**
 * Trạng thái của model
 */
enum class ModelState {
    NOT_DOWNLOADED,     // Chưa tải
    DOWNLOADING,        // Đang tải
    DOWNLOAD_PAUSED,    // Tạm dừng
    DOWNLOADED,         // Đã tải xong
    LOADING,            // Đang nạp vào RAM
    LOADED,             // Đã nạp xong, sẵn sàng dùng
    ERROR,              // Lỗi
    CORRUPTED           // File bị hỏng
}

/**
 * Thông tin model đã tải về
 */
data class DownloadedModel(
    val config: ModelConfig,
    val localPath: String,
    val state: ModelState,
    val downloadedAt: Long = System.currentTimeMillis(),
    val lastUsedAt: Long? = null,
    val usageCount: Int = 0,
    val errorMessage: String? = null
) {
    val fileSize: Long
        get() = try {
            java.io.File(localPath).length()
        } catch (e: Exception) {
            0L
        }
}
