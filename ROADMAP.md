# Roadmap - Offline AI Translation Hub

## Trạng thái hiện tại

| Thành phần | Trạng thái | Ghi chú |
|------------|-----------|---------|
| Architecture & Interfaces | ✅ Hoàn thành | Strategy Pattern, AI Engine Manager, Hardware Profiler |
| Model Config & Hub Interface | ✅ Hoàn thành | 8 models mặc định, IModelHub interface |
| JNI Stubs | ✅ Hoàn thành | whisper_jni, llama_jni, cpu_features (chưa implement đầy đủ) |
| UI Demo | ✅ Hoàn thành | 4 tabs: Home, Hardware, Models, Architecture |
| Build System (simple) | ✅ Hoàn thành | Không cần NDK/CMake để build |

---

## Giai đoạn 1: Database & Infrastructure (Tuần 1-2)

### 1.1 Room Database

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/data/
├── database/
│   ├── AppDatabase.kt              # Room Database class
│   ├── dao/
│   │   ├── TranslationDao.kt       # DAO cho lịch sử dịch
│   │   ├── SummaryDao.kt           # DAO cho lịch sử tóm tắt
│   │   └── ModelDao.kt             # DAO cho model đã tải
│   └── entities/
│       ├── TranslationEntity.kt    # Entity lịch sử dịch
│       ├── SummaryEntity.kt        # Entity lịch sử tóm tắt
│       └── ModelEntity.kt          # Entity model đã tải
├── repository/
│   └── AppRepository.kt            # Repository pattern
└── di/
    └── DatabaseModule.kt           # DI setup (Hilt/Koin)
```

**TranslationEntity.kt:**
```kotlin
@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val mode: String, // "text", "conversation", "ocr"
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translations ORDER BY timestamp DESC")
    suspend fun getAll(): List<TranslationEntity>
    
    @Insert
    suspend fun insert(translation: TranslationEntity)
    
    @Query("DELETE FROM translations WHERE id = :id")
    suspend fun delete(id: String)
    
    @Query("DELETE FROM translations")
    suspend fun deleteAll()
}
```

### 1.2 Dependency Injection

**Lựa chọn:** Hilt (khuyến nghị) hoặc Koin

**app/build.gradle.kts thêm:**
```kotlin
plugins {
    id("com.google.dagger.hilt.android") version "2.48"
    kapt("com.google.dagger.hilt-compiler") version "2.48"
}

dependencies {
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
}
```

### 1.3 Navigation Setup

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/navigation/
├── NavGraph.kt               # Navigation graph
├── Screen.kt                 # Screen routes enum
└── NavigationState.kt        # Navigation state holder
```

**Screen.kt:**
```kotlin
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Conversation : Screen("conversation")
    object Summarize : Screen("summarize")
    object OCR : Screen("ocr")
    object ModelHub : Screen("model_hub")
    object History : Screen("history")
    object Settings : Screen("settings")
}
```

### 1.4 Permission Handler

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/core/permission/
└── PermissionHandler.kt        # Runtime permission helper
```

**Permissions cần xin:**
- `RECORD_AUDIO` - Ghi âm cho STT
- `CAMERA` - OCR
- `POST_NOTIFICATIONS` - Download progress
- `READ_EXTERNAL_STORAGE` - Import model (Android < 13)

---

## Giai đoạn 2: AI Engine Implementation (Tuần 3-5)

### 2.1 Whisper.cpp Integration

**Bước 1: Clone submodules**
```bash
cd app/src/main/cpp
git clone https://github.com/ggerganov/whisper.cpp.git
cd whisper.cpp
git checkout v1.6.0  # Stable version
```

**Bước 2: Tải model test**
```bash
cd whisper.cpp/models
curl -L "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin" -o ggml-tiny.bin
```

**Bước 3: Cập nhật CMakeLists.txt**
```cmake
# Khôi phục lại phần NDK/CMake đã xóa trong app/build.gradle.kts
# Thêm externalNativeBuild block
```

**Bước 4: Implement WhisperCppRecognizer**
```
app/src/main/java/com/offlineai/translationhub/engine/stt/
├── WhisperCppRecognizer.kt     # Implement ISpeechRecognizer
├── AudioRecorder.kt            # AudioRecord wrapper
└── AudioProcessor.kt           # Resample, normalize audio
```

**WhisperCppRecognizer.kt:**
```kotlin
class WhisperCppRecognizer(
    private val context: Context,
    private val engine: WhisperCppEngine
) : ISpeechRecognizer {
    
    private val audioRecorder = AudioRecorder()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _results = MutableSharedFlow<SpeechResult>()
    
    override suspend fun initialize(modelPath: String, languageCode: String): Result<Unit> {
        return engine.initialize(modelPath, languageCode)
    }
    
    override fun startListening(): Flow<SpeechResult> {
        scope.launch {
            audioRecorder.startRecording { audioData ->
                val result = engine.processAudio(audioData, audioData.size)
                result.onSuccess { text ->
                    _results.emit(SpeechResult(text, confidence = 0.9f, isFinal = true))
                }
            }
        }
        return _results.asSharedFlow()
    }
    
    override fun stopListening() {
        audioRecorder.stopRecording()
    }
    
    override fun release() {
        stopListening()
        engine.release()
    }
}
```

### 2.2 ONNX Translator

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/engine/translation/
├── OnnxTranslator.kt           # Implement ITranslator
├── BertTokenizer.kt            # Tokenizer cho MarianMT
├── BertDetokenizer.kt          # Detokenizer
└── ONNXModelLoader.kt          # Load ONNX model
```

**Dependencies thêm:**
```kotlin
implementation("com.microsoft.onnxruntime:onnxruntime-android:1.16.3")
```

**OnnxTranslator.kt:**
```kotlin
class OnnxTranslator : ITranslator {
    private var session: OrtSession? = null
    private var tokenizer: BertTokenizer? = null
    private var env: OrtEnvironment? = null
    
    override suspend fun initialize(modelPath: String, sourceLang: String, targetLang: String): Result<Unit> {
        return try {
            env = OrtEnvironment.getEnvironment()
            val sessionOptions = OrtSession.SessionOptions()
            sessionOptions.setIntraOpNumThreads(2)
            sessionOptions.setInterOpNumThreads(2)
            
            session = env!!.createSession(modelPath, sessionOptions)
            tokenizer = BertTokenizer(sourceLang, targetLang)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun translate(text: String): Result<TranslationResult> {
        val inputTokens = tokenizer?.encode(text) ?: return Result.failure(Exception("Tokenizer not initialized"))
        
        val inputTensor = OnnxTensor.createTensor(env!!, inputTokens)
        val outputs = session?.run(mapOf("input_ids" to inputTensor))
        
        val outputIds = outputs?.get(0)?.value as Array<Array<LongArray>>
        val translatedText = tokenizer?.decode(outputIds[0][0]) ?: ""
        
        return Result.success(TranslationResult(
            sourceText = text,
            translatedText = translatedText,
            sourceLanguage = sourceLanguage ?: "",
            targetLanguage = targetLanguage ?: ""
        ))
    }
    
    override fun release() {
        session?.close()
        session = null
    }
}
```

### 2.3 Llama.cpp Summarizer

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/engine/llm/
├── LlamaCppSummarizer.kt       # Implement ISummarizer
├── PromptTemplate.kt           # Prompt templates cho summarization
└── TextChunker.kt              # Chia text thành chunks
```

**Bước 1: Clone llama.cpp**
```bash
cd app/src/main/cpp
git clone https://github.com/ggerganov/llama.cpp.git
cd llama.cpp
git checkout b3543  # Stable version
```

**Bước 2: Tải model Qwen2.5**
```bash
# Tải từ Hugging Face
curl -L "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf" -o model.gguf
```

### 2.4 ML Kit OCR Engine

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/engine/ocr/
├── MLKitOCREngine.kt           # Implement IOCREngine
├── TextOverlayView.kt          # Compose view cho text overlay
└── ImageProcessor.kt           # Xử lý ảnh trước OCR
```

---

## Giai đoạn 3: Model Hub (Tuần 6-7)

### 3.1 HuggingFace API Client

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/data/remote/
├── HuggingFaceApi.kt           # Retrofit interface
├── model/
│   ├── HFModelInfo.kt          # Data class cho API response
│   └── HFFileInfo.kt           # File info
└── dto/
    └── ModelSearchResponse.kt  # Search response DTO
```

**HuggingFaceApi.kt:**
```kotlin
interface HuggingFaceApi {
    @GET("api/models")
    suspend fun searchModels(
        @Query("search") search: String,
        @Query("limit") limit: Int = 20
    ): List<HFModelInfo>
    
    @GET("{repo}/resolve/{revision}/{filename}")
    fun downloadModel(
        @Path("repo", encoded = true) repo: String,
        @Path("revision") revision: String = "main",
        @Path("filename", encoded = true) filename: String
    ): Call<ResponseBody>
}
```

### 3.2 Download Manager

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/core/download/
├── ModelDownloadWorker.kt      # WorkManager worker
├── DownloadManager.kt          # Quản lý downloads
├── DownloadProgress.kt         # Progress data class
└── DownloadQueue.kt            # Queue management
```

**ModelDownloadWorker.kt:**
```kotlin
class ModelDownloadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val modelId = inputData.getString("model_id") ?: return Result.failure()
        val downloadUrl = inputData.getString("download_url") ?: return Result.failure()
        
        val modelConfig = DefaultModelsProvider.getModelById(modelId)
            ?: return Result.failure()
        
        // Check hardware compatibility
        val profiler = HardwareProfiler.getInstance(applicationContext)
        val canDownload = profiler.canDownloadModel(modelConfig.sizeBytes)
        if (!canDownload.canDownload) {
            return Result.failure()
        }
        
        // Download with progress
        val destFile = File(getModelDirectory(), modelConfig.id)
        return try {
            downloadWithProgress(downloadUrl, destFile) { progress ->
                setProgress(workDataOf("progress" to progress))
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
```

### 3.3 Model Storage

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/core/storage/
├── ModelStorageManager.kt      # Quản lý model files
└── ModelValidator.kt           # Checksum validation
```

---

## Giai đoạn 4: UI Screens (Tuần 8-10)

### 4.1 Conversation Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/conversation/
├── ConversationScreen.kt       # Main UI
├── ConversationViewModel.kt    # ViewModel
├── components/
│   ├── MessageBubble.kt        # Chat bubble component
│   ├── LanguageSelector.kt     # Language picker
│   ├── RecordButton.kt         # Push-to-talk button
│   └── TranslationCard.kt      # Translation result card
```

**UI Flow:**
```
[Language A ▼]  ←→  [Language B ▼]
═══════════════════════════════════
┌─────────────────────────────────┐
│  👤 Hello, how are you?         │
│  👤 Xin chào, bạn khỏe không?   │
├─────────────────────────────────┤
│  🤖 Tôi khỏe, cảm ơn bạn!       │
│  🤖 I'm fine, thank you!        │
└─────────────────────────────────┘
[🎤 Hold to speak A]    [🎤 Hold to speak B]
```

### 4.2 Summarize Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/summarize/
├── SummarizeScreen.kt
├── SummarizeViewModel.kt
└── components/
    ├── AudioWaveform.kt          # Audio visualization
    ├── SummaryResult.kt          # Summary display
    └── KeyPointsList.kt          # Key points list
```

### 4.3 OCR Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/ocr/
├── OCRScreen.kt
├── OCRViewModel.kt
├── CameraPreview.kt              # CameraX preview
└── TextOverlay.kt                # Text overlay on image
```

### 4.4 Model Hub Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/modelhub/
├── ModelHubScreen.kt
├── ModelHubViewModel.kt
└── components/
    ├── ModelCard.kt              # Model item with download button
    ├── DownloadProgress.kt       # Progress indicator
    └── ModelFilter.kt            # Filter by type
```

### 4.5 History Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/history/
├── HistoryScreen.kt
└── HistoryViewModel.kt
```

### 4.6 Settings Screen

**Files cần tạo:**
```
app/src/main/java/com/offlineai/translationhub/ui/settings/
└── SettingsScreen.kt
```

**Settings options:**
- Default source/target languages
- Default model for each feature
- Storage location
- Clear history
- About

---

## Giai đoạn 5: Optimization & Testing (Tuần 11-12)

### 5.1 Memory Management

- [ ] Integrate LeakCanary
- [ ] Profile RAM usage per model
- [ ] Implement model auto-unload on low memory
- [ ] Add memory warning system

### 5.2 Performance

- [ ] Benchmark model load times
- [ ] Optimize audio processing pipeline
- [ ] Add caching for translations
- [ ] Implement lazy loading for history

### 5.3 Testing

**Unit Tests:**
```
app/src/test/java/com/offlineai/translationhub/
├── HardwareProfilerTest.kt
├── ModelConfigTest.kt
├── TranslationDaoTest.kt
└── AudioProcessorTest.kt
```

**UI Tests:**
```
app/src/androidTest/java/com/offlineai/translationhub/
├── ConversationScreenTest.kt
├── ModelHubScreenTest.kt
└── HistoryScreenTest.kt
```

---

## 📊 Tổng quan tiến độ

```
✅ Bước 1: Kiến trúc nền móng          [████████████████████] 100%
🔲 Bước 2: Database & Infrastructure  [                    ]   0%
🔲 Bước 3: AI Engine Implementation   [                    ]   0%
🔲 Bước 4: Model Hub                  [                    ]   0%
🔲 Bước 5: UI Screens                 [                    ]   0%
🔲 Bước 6: Optimization & Testing     [                    ]   0%
```

---

## 🎯 MVP Target

Để có MVP chạy được, chỉ cần:
1. ✅ Architecture (xong)
2. 🔲 Whisper STT (Bước 3.1)
3. 🔲 ONNX Translator (Bước 3.2)
4. 🔲 Conversation Screen (Bước 4.1)

**Thời gian ước tính MVP: 3-4 tuần**
