package com.offlineai.translationhub.core.engine

import android.content.Context
import android.util.Log
import com.offlineai.translationhub.core.ai.ISpeechRecognizer
import com.offlineai.translationhub.core.ai.ISummarizer
import com.offlineai.translationhub.core.ai.ITranslator
import com.offlineai.translationhub.core.ai.IOCREngine
import com.offlineai.translationhub.core.hardware.HardwareProfiler
import com.offlineai.translationhub.core.model.ModelConfig
import com.offlineai.translationhub.core.model.ModelState
import com.offlineai.translationhub.core.model.ModelType
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * AI Engine Manager - Quản lý lifecycle của các AI engine
 * 
 * Nguyên tắc cốt lõi:
 * 1. Load-on-Demand: Chỉ nạp model khi cần dùng
 * 2. Active Unload: Giải phóng engine cũ TRƯỚC khi nạp engine mới
 * 3. Single Active: Chỉ MỘT engine loại được active tại một thời điểm
 * 4. Hardware-Aware: Kiểm tra phần cứng trước khi nạp
 */
class AIEngineManager private constructor(context: Context) {
    
    companion object {
        private const val TAG = "AIEngineManager"
        
        @Volatile
        private var INSTANCE: AIEngineManager? = null
        
        fun getInstance(context: Context): AIEngineManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AIEngineManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    private val hardwareProfiler = HardwareProfiler.getInstance(context)
    private val mutex = Mutex()
    
    // ========================================================================
    // ACTIVE ENGINES (Chỉ một engine mỗi loại được active)
    // ========================================================================
    
    @Volatile
    private var _activeSpeechRecognizer: ISpeechRecognizer? = null
    @Volatile
    private var _activeTranslator: ITranslator? = null
    @Volatile
    private var _activeSummarizer: ISummarizer? = null
    @Volatile
    private var _activeOCREngine: IOCREngine? = null
    
    // ========================================================================
    // ENGINE STATE
    // ========================================================================
    
    private val _engineStates = mutableMapOf<String, EngineState>()
    
    data class EngineState(
        val modelConfig: ModelConfig,
        val state: ModelState,
        val loadedAt: Long = System.currentTimeMillis(),
        val lastUsedAt: Long = System.currentTimeMillis(),
        val memoryUsageEstimate: Long = 0
    )
    
    // ========================================================================
    // PUBLIC API - SPEECH RECOGNIZER
    // ========================================================================
    
    /**
     * Lấy SpeechRecognizer đang active hoặc tạo mới
     * Nếu đã có engine khác đang active, sẽ unload trước
     */
    suspend fun getSpeechRecognizer(
        factory: ISpeechRecognizerFactory,
        modelConfig: ModelConfig
    ): Result<ISpeechRecognizer> = mutex.withLock {
        return try {
            // Kiểm tra phần cứng
            val hwCheck = hardwareProfiler.canRunModel(modelConfig.estimatedMemoryBytes)
            if (!hwCheck.canDownload) {
                return Result.failure(
                    InsufficientHardwareException(
                        "Không đủ RAM để chạy model ${modelConfig.name}. " +
                        "Cần: ${modelConfig.minRamFormatted}, " +
                        "Khả dụng: ${formatBytes(hwCheck.availableRam)}"
                    )
                )
            }
            
            // Nếu đã có engine active với cùng model, trả về luôn
            val current = _activeSpeechRecognizer
            if (current != null && isSameModel(modelConfig)) {
                updateLastUsed(modelConfig.id)
                return Result.success(current)
            }
            
            // Unload engine cũ nếu có
            unloadSpeechRecognizer()
            
            // Tạo và nạp engine mới
            val newEngine = factory.createWhisperRecognizer()
            val modelPath = getModelPath(modelConfig)
                ?: return Result.failure(ModelNotDownloadedException(modelConfig.id))
            
            val initResult = newEngine.initialize(modelPath, modelConfig.language ?: "auto")
            if (initResult.isSuccess) {
                _activeSpeechRecognizer = newEngine
                updateEngineState(modelConfig, ModelState.LOADED, modelConfig.estimatedMemoryBytes)
                Log.d(TAG, "SpeechRecognizer loaded: ${modelConfig.name}")
                Result.success(newEngine)
            } else {
                newEngine.release()
                Result.failure(initResult.exceptionOrNull() ?: Exception("Failed to initialize"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading SpeechRecognizer", e)
            Result.failure(e)
        }
    }
    
    /**
     * Unload SpeechRecognizer hiện tại
     */
    suspend fun unloadSpeechRecognizer() = mutex.withLock {
        _activeSpeechRecognizer?.let { engine ->
            try {
                engine.release()
                Log.d(TAG, "SpeechRecognizer unloaded")
            } catch (e: Exception) {
                Log.e(TAG, "Error unloading SpeechRecognizer", e)
            }
        }
        _activeSpeechRecognizer = null
        clearEngineState(ModelType.STT)
    }
    
    // ========================================================================
    // PUBLIC API - TRANSLATOR
    // ========================================================================
    
    suspend fun getTranslator(
        factory: ITranslatorFactory,
        modelConfig: ModelConfig
    ): Result<ITranslator> = mutex.withLock {
        return try {
            val hwCheck = hardwareProfiler.canRunModel(modelConfig.estimatedMemoryBytes)
            if (!hwCheck.canDownload) {
                return Result.failure(
                    InsufficientHardwareException(
                        "Không đủ RAM để chạy model ${modelConfig.name}"
                    )
                )
            }
            
            val current = _activeTranslator
            if (current != null && isSameModel(modelConfig)) {
                updateLastUsed(modelConfig.id)
                return Result.success(current)
            }
            
            unloadTranslator()
            
            val newEngine = factory.createMarianTranslator()
            val modelPath = getModelPath(modelConfig)
                ?: return Result.failure(ModelNotDownloadedException(modelConfig.id))
            
            val langPair = modelConfig.languagePair
                ?: return Result.failure(Exception("Language pair not specified"))
            
            val initResult = newEngine.initialize(modelPath, langPair.sourceLanguage, langPair.targetLanguage)
            if (initResult.isSuccess) {
                _activeTranslator = newEngine
                updateEngineState(modelConfig, ModelState.LOADED, modelConfig.estimatedMemoryBytes)
                Log.d(TAG, "Translator loaded: ${modelConfig.name}")
                Result.success(newEngine)
            } else {
                newEngine.release()
                Result.failure(initResult.exceptionOrNull() ?: Exception("Failed to initialize"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading Translator", e)
            Result.failure(e)
        }
    }
    
    suspend fun unloadTranslator() = mutex.withLock {
        _activeTranslator?.let { engine ->
            try {
                engine.release()
                Log.d(TAG, "Translator unloaded")
            } catch (e: Exception) {
                Log.e(TAG, "Error unloading Translator", e)
            }
        }
        _activeTranslator = null
        clearEngineState(ModelType.TRANSLATION)
    }
    
    // ========================================================================
    // PUBLIC API - SUMMARIZER
    // ========================================================================
    
    suspend fun getSummarizer(
        factory: ISummarizerFactory,
        modelConfig: ModelConfig
    ): Result<ISummarizer> = mutex.withLock {
        return try {
            val hwCheck = hardwareProfiler.canRunModel(modelConfig.estimatedMemoryBytes)
            if (!hwCheck.canDownload) {
                return Result.failure(
                    InsufficientHardwareException(
                        "Không đủ RAM để chạy model ${modelConfig.name}"
                    )
                )
            }
            
            val current = _activeSummarizer
            if (current != null && isSameModel(modelConfig)) {
                updateLastUsed(modelConfig.id)
                return Result.success(current)
            }
            
            unloadSummarizer()
            
            val newEngine = factory.createQwenSummarizer()
            val modelPath = getModelPath(modelConfig)
                ?: return Result.failure(ModelNotDownloadedException(modelConfig.id))
            
            val initResult = newEngine.initialize(modelPath)
            if (initResult.isSuccess) {
                _activeSummarizer = newEngine
                updateEngineState(modelConfig, ModelState.LOADED, modelConfig.estimatedMemoryBytes)
                Log.d(TAG, "Summarizer loaded: ${modelConfig.name}")
                Result.success(newEngine)
            } else {
                newEngine.release()
                Result.failure(initResult.exceptionOrNull() ?: Exception("Failed to initialize"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading Summarizer", e)
            Result.failure(e)
        }
    }
    
    suspend fun unloadSummarizer() = mutex.withLock {
        _activeSummarizer?.let { engine ->
            try {
                engine.release()
                Log.d(TAG, "Summarizer unloaded")
            } catch (e: Exception) {
                Log.e(TAG, "Error unloading Summarizer", e)
            }
        }
        _activeSummarizer = null
        clearEngineState(ModelType.LLM)
    }
    
    // ========================================================================
    // PUBLIC API - OCR ENGINE
    // ========================================================================
    
    suspend fun getOCREngine(
        factory: IOCREngineFactory,
        languages: List<String> = listOf("en", "vi")
    ): Result<IOCREngine> = mutex.withLock {
        return try {
            val current = _activeOCREngine
            if (current != null) {
                return Result.success(current)
            }
            
            val newEngine = factory.createMLKitEngine()
            val initResult = newEngine.initialize(languages)
            if (initResult.isSuccess) {
                _activeOCREngine = newEngine
                Log.d(TAG, "OCR engine loaded")
                Result.success(newEngine)
            } else {
                newEngine.release()
                Result.failure(initResult.exceptionOrNull() ?: Exception("Failed to initialize"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading OCR Engine", e)
            Result.failure(e)
        }
    }
    
    suspend fun unloadOCREngine() = mutex.withLock {
        _activeOCREngine?.let { engine ->
            try {
                engine.release()
                Log.d(TAG, "OCR engine unloaded")
            } catch (e: Exception) {
                Log.e(TAG, "Error unloading OCR Engine", e)
            }
        }
        _activeOCREngine = null
        clearEngineState(ModelType.OCR)
    }
    
    // ========================================================================
    // CRITICAL: UNLOAD ALL - Khi chuyển chế độ hoàn toàn
    // ========================================================================
    
    /**
     * Giải phóng TẤT CẢ engine - Gọi khi chuyển giữa các chế độ
     * Ví dụ: Từ Dịch hội thoại -> Tóm tắt
     */
    suspend fun unloadAllEngines() = mutex.withLock {
        Log.d(TAG, "=== Unloading ALL engines ===")
        unloadSpeechRecognizer()
        unloadTranslator()
        unloadSummarizer()
        unloadOCREngine()
        Log.d(TAG, "=== All engines unloaded ===")
    }
    
    // ========================================================================
    // HARDWARE CHECK
    // ========================================================================
    
    /**
     * Kiểm tra nhanh phần cứng trước khi cho phép tải model
     */
    fun canDownloadModel(modelConfig: ModelConfig): Boolean {
        return hardwareProfiler.canDownloadModel(modelConfig.sizeBytes).canDownload
    }
    
    /**
     * Lấy thông tin phần cứng hiện tại
     */
    fun getHardwareStatus(): HardwareStatus {
        return HardwareStatus(
            totalRam = hardwareProfiler.getTotalRam(),
            availableRam = hardwareProfiler.getAvailableRam(),
            ramUsagePercent = hardwareProfiler.getRamUsagePercent(),
            isLowMemory = hardwareProfiler.isLowMemory(),
            availableStorage = hardwareProfiler.getAvailableStorage(),
            cpuArchitecture = hardwareProfiler.getCpuArchitecture(),
            activeEngines = getActiveEnginesCount()
        )
    }
    
    // ========================================================================
    // INTERNAL HELPERS
    // ========================================================================
    
    private fun isSameModel(modelConfig: ModelConfig): Boolean {
        val state = _engineStates[modelConfig.id]
        return state?.state == ModelState.LOADED
    }
    
    private fun getModelPath(modelConfig: ModelConfig): String? {
        // TODO: Lấy path từ ModelHub hoặc Database
        // Tạm thời trả về path mặc định
        return null
    }
    
    private fun updateEngineState(modelConfig: ModelConfig, state: ModelState, memoryUsage: Long) {
        _engineStates[modelConfig.id] = EngineState(
            modelConfig = modelConfig,
            state = state,
            memoryUsageEstimate = memoryUsage
        )
    }
    
    private fun clearEngineState(type: ModelType) {
        val keysToRemove = _engineStates.filterValues { 
            it.modelConfig.type == type 
        }.keys
        keysToRemove.forEach { _engineStates.remove(it) }
    }
    
    private fun updateLastUsed(modelId: String) {
        _engineStates[modelId]?.let { state ->
            _engineStates[modelId] = state.copy(
                lastUsedAt = System.currentTimeMillis()
            )
        }
    }
    
    private fun getActiveEnginesCount(): Int {
        var count = 0
        if (_activeSpeechRecognizer != null) count++
        if (_activeTranslator != null) count++
        if (_activeSummarizer != null) count++
        if (_activeOCREngine != null) count++
        return count
    }
    
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024 * 1024 -> String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024L * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024))
            else -> "$bytes B"
        }
    }
}

/**
 * Trạng thái phần cứng hiện tại
 */
data class HardwareStatus(
    val totalRam: Long,
    val availableRam: Long,
    val ramUsagePercent: Float,
    val isLowMemory: Boolean,
    val availableStorage: Long,
    val cpuArchitecture: String,
    val activeEngines: Int
)

/**
 * Custom Exceptions
 */
class InsufficientHardwareException(message: String) : Exception(message)
class ModelNotDownloadedException(val modelId: String) : Exception("Model $modelId not downloaded")
class EngineAlreadyLoadedException(message: String) : Exception(message)
