package com.offlineai.translationhub.core.model

/**
 * Danh sách model mặc định được đề xuất
 * Đây là các model tối ưu cho thiết bị Android tầm trung
 */
object DefaultModelsProvider {
    
    // ========================================================================
    // STT Models (Whisper)
    // ========================================================================
    
    val whisperTiny = ModelConfig(
        id = "whisper_tiny_en",
        name = "Whisper Tiny (English)",
        type = ModelType.STT,
        format = ModelFormat.GGUF,
        sizeBytes = 75L * 1024 * 1024, // ~75MB
        description = "Model Whisper Tiny cho tiếng Anh. Nhanh, nhẹ, phù hợp thiết bị yếu.",
        language = "en",
        huggingFaceRepo = "ggerganov/whisper.cpp",
        huggingFaceFilename = "ggml-tiny.bin",
        downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin",
        estimatedMemoryBytes = 150L * 1024 * 1024,
        minRamRequired = 200L * 1024 * 1024,
        isDefault = true,
        tags = listOf("stt", "whisper", "english", "tiny")
    )
    
    val whisperTinyVietnamese = ModelConfig(
        id = "whisper_tiny_vi",
        name = "Whisper Tiny (Vietnamese)",
        type = ModelType.STT,
        format = ModelFormat.GGUF,
        sizeBytes = 75L * 1024 * 1024,
        description = "Model Whisper Tiny cho tiếng Việt. Hỗ trợ nhận diện giọng nói tiếng Việt.",
        language = "vi",
        huggingFaceRepo = "ggerganov/whisper.cpp",
        huggingFaceFilename = "ggml-tiny.bin",
        downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin",
        estimatedMemoryBytes = 150L * 1024 * 1024,
        minRamRequired = 200L * 1024 * 1024,
        isDefault = true,
        tags = listOf("stt", "whisper", "vietnamese", "tiny")
    )
    
    val whisperBase = ModelConfig(
        id = "whisper_base",
        name = "Whisper Base (Multilingual)",
        type = ModelType.STT,
        format = ModelFormat.GGUF,
        sizeBytes = 142L * 1024 * 1024, // ~142MB
        description = "Model Whisper Base đa ngôn ngữ. Cân bằng giữa tốc độ và độ chính xác.",
        language = "multi",
        huggingFaceRepo = "ggerganov/whisper.cpp",
        huggingFaceFilename = "ggml-base.bin",
        downloadUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin",
        estimatedMemoryBytes = 300L * 1024 * 1024,
        minRamRequired = 400L * 1024 * 1024,
        tags = listOf("stt", "whisper", "multilingual", "base")
    )
    
    // ========================================================================
    // Translation Models (MarianMT ONNX)
    // ========================================================================
    
    val marianEnVi = ModelConfig(
        id = "marian_en_vi",
        name = "MarianMT English <-> Vietnamese",
        type = ModelType.TRANSLATION,
        format = ModelFormat.ONNX,
        sizeBytes = 50L * 1024 * 1024, // ~50MB
        description = "Model dịch Anh-Việt sử dụng MarianMT (ONNX).",
        languagePair = LanguagePairInfo("en", "vi", "English", "Tiếng Việt"),
        huggingFaceRepo = "Helsinki-NLP/opus-mt-en-vi",
        estimatedMemoryBytes = 150L * 1024 * 1024,
        minRamRequired = 200L * 1024 * 1024,
        isDefault = true,
        tags = listOf("translation", "marian", "english", "vietnamese")
    )
    
    val marianViEn = ModelConfig(
        id = "marian_vi_en",
        name = "MarianMT Vietnamese <-> English",
        type = ModelType.TRANSLATION,
        format = ModelFormat.ONNX,
        sizeBytes = 50L * 1024 * 1024,
        description = "Model dịch Việt-Anh sử dụng MarianMT (ONNX).",
        languagePair = LanguagePairInfo("vi", "en", "Tiếng Việt", "English"),
        huggingFaceRepo = "Helsinki-NLP/opus-mt-vi-en",
        estimatedMemoryBytes = 150L * 1024 * 1024,
        minRamRequired = 200L * 1024 * 1024,
        isDefault = true,
        tags = listOf("translation", "marian", "vietnamese", "english")
    )
    
    val marianEnZh = ModelConfig(
        id = "marian_en_zh",
        name = "MarianMT English <-> Chinese",
        type = ModelType.TRANSLATION,
        format = ModelFormat.ONNX,
        sizeBytes = 55L * 1024 * 1024,
        description = "Model dịch Anh-Trung sử dụng MarianMT (ONNX).",
        languagePair = LanguagePairInfo("en", "zh", "English", "中文"),
        huggingFaceRepo = "Helsinki-NLP/opus-mt-en-zh",
        estimatedMemoryBytes = 160L * 1024 * 1024,
        minRamRequired = 200L * 1024 * 1024,
        tags = listOf("translation", "marian", "english", "chinese")
    )
    
    // ========================================================================
    // LLM Models (Qwen2.5, Llama)
    // ========================================================================
    
    val qwen25_0_5b_instruct = ModelConfig(
        id = "qwen25_0_5b_instruct",
        name = "Qwen2.5-0.5B-Instruct (GGUF 4-bit)",
        type = ModelType.LLM,
        format = ModelFormat.GGUF,
        sizeBytes = 400L * 1024 * 1024, // ~400MB
        description = "Model LLM nhỏ gọn cho tóm tắt văn bản. Lượng tử hóa 4-bit, tối ưu cho mobile.",
        language = "multi",
        huggingFaceRepo = "Qwen/Qwen2.5-0.5B-Instruct-GGUF",
        huggingFaceFilename = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
        estimatedMemoryBytes = 800L * 1024 * 1024,
        minRamRequired = 1024L * 1024 * 1024,
        isDefault = true,
        tags = listOf("llm", "qwen", "summarization", "4bit")
    )
    
    val qwen25_1_5b_instruct = ModelConfig(
        id = "qwen25_1_5b_instruct",
        name = "Qwen2.5-1.5B-Instruct (GGUF 4-bit)",
        type = ModelType.LLM,
        format = ModelFormat.GGUF,
        sizeBytes = 950L * 1024 * 1024, // ~950MB
        description = "Model LLM lớn hơn cho chất lượng tóm tắt tốt hơn. Yêu cầu RAM >= 2GB.",
        language = "multi",
        huggingFaceRepo = "Qwen/Qwen2.5-1.5B-Instruct-GGUF",
        huggingFaceFilename = "qwen2.5-1.5b-instruct-q4_k_m.gguf",
        estimatedMemoryBytes = 1500L * 1024 * 1024,
        minRamRequired = 2048L * 1024 * 1024,
        tags = listOf("llm", "qwen", "summarization", "4bit")
    )
    
    // ========================================================================
    // Danh sách tất cả model mặc định
    // ========================================================================
    
    fun getAllDefaultModels(): List<ModelConfig> = listOf(
        // STT
        whisperTiny,
        whisperTinyVietnamese,
        whisperBase,
        
        // Translation
        marianEnVi,
        marianViEn,
        marianEnZh,
        
        // LLM
        qwen25_0_5b_instruct,
        qwen25_1_5b_instruct
    )
    
    /**
     * Lấy model theo ID
     */
    fun getModelById(id: String): ModelConfig? {
        return getAllDefaultModels().find { it.id == id }
    }
    
    /**
     * Lấy model theo loại
     */
    fun getModelsByType(type: ModelType): List<ModelConfig> {
        return getAllDefaultModels().filter { it.type == type }
    }
    
    /**
     * Lấy model mặc định cho từng loại
     */
    fun getDefaultModelForType(type: ModelType): ModelConfig? {
        return getAllDefaultModels().find { it.type == type && it.isDefault }
    }
}
