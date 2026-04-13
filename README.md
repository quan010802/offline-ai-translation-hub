# Offline AI Translation Hub

Ứng dụng Android dịch thuật và xử lý ngôn ngữ **hoàn toàn offline** sử dụng AI on-device.

## Tính năng chính

| Tính năng | Mô tả | Công nghệ |
|-----------|-------|-----------|
| **Dịch hội thoại trực tiếp** | Giọng nói → Văn bản → Dịch → TTS | Whisper.cpp + ONNX + TTS |
| **Tóm tắt hội thoại** | Ghi âm → STT → LLM tóm tắt | Whisper.cpp + Llama.cpp |
| **OCR & Dịch bảng biểu** | Camera → OCR → Dịch → Overlay | ML Kit + ONNX |
| **Model Hub** | Tải model từ Hugging Face, import từ SAF | WorkManager + Retrofit |

## Kiến trúc tổng thể

```
┌─────────────────────────────────────────────────────────────────┐
│                        UI Layer (Compose)                       │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────┐ ┌────────────┐ │
│  │ Conversation │ │  Summarize   │ │   OCR    │ │ Model Hub  │ │
│  │    Screen    │ │    Screen    │ │  Screen  │ │   Screen   │ │
│  └──────┬───────┘ └──────┬───────┘ └────┬─────┘ └─────┬──────┘ │
├─────────┼────────────────┼──────────────┼──────────────┼────────┤
│                    ViewModel Layer (MVVM)                  │
├─────────┼────────────────┼──────────────┼──────────────┼────────┤
│         ▼                ▼              ▼              ▼        │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              AIEngineManager (Singleton)                  │  │
│  │  ┌─────────────────────────────────────────────────────┐ │  │
│  │  │  Load-on-Demand & Active Unload Mechanism           │ │  │
│  │  │  - Chỉ 1 engine active mỗi loại                     │ │  │
│  │  │  - Unload engine cũ trước khi nạp engine mới        │ │  │
│  │  │  - Hardware-aware (check RAM trước khi load)        │ │  │
│  │  └─────────────────────────────────────────────────────┘ │  │
│  └──────┬──────────┬──────────────┬──────────────┬──────────┘  │
├─────────┼──────────┼──────────────┼──────────────┼─────────────┤
│    ▼     ▼          ▼              ▼              ▼            │
│ ┌─────┐┌─────┐ ┌─────────┐ ┌───────────┐ ┌──────────────┐    │
│ │ISpeech││ITrans│ │ISummariz│ │ IOCREngine │ │  IModelHub   │    │
│ │Recognizer│lator│ │er      │ │           │ │              │    │
│ └──┬──┘└──┬──┘ └────┬────┘ └─────┬─────┘ └──────┬───────┘    │
│    │      │         │            │               │            │
│ ┌──┴──┐┌──┴──┐ ┌────┴────┐ ┌────┴─────┐ ┌──────┴───────┐    │
│ │Whisper││Marian│ │ Qwen   │ │ ML Kit  │ │ HuggingFace  │    │
│ │ .cpp │ │ ONNX │ │ .cpp   │ │ Vision  │ │   API        │    │
│ └─────┘└──────┘ └────────┘ └─────────┘ └──────────────┘    │
├─────────────────────────────────────────────────────────────────┤
│                    Hardware Profiler                            │
│  - Check RAM (total, available, low memory)                    │
│  - Check Storage (available, total)                            │
│  - CPU Architecture (arm64-v8a, NEON, FP16)                    │
│  - Model compatibility rules:                                  │
│    * Model >500MB && RAM <800MB → BLOCK                        │
│    * Model >1GB && RAM <1.5GB → BLOCK                          │
└─────────────────────────────────────────────────────────────────┘
```

## Cấu trúc thư mục

```
app/
├── src/main/
│   ├── java/com/offlineai/translationhub/
│   │   ├── OfflineAIApplication.kt        # Application class
│   │   ├── core/
│   │   │   ├── ai/                        # Strategy Pattern Interfaces
│   │   │   │   ├── ISpeechRecognizer.kt
│   │   │   │   ├── ITranslator.kt
│   │   │   │   ├── ISummarizer.kt
│   │   │   │   └── IOCREngine.kt
│   │   │   ├── engine/
│   │   │   │   └── AIEngineManager.kt     # Load-on-Demand Manager
│   │   │   ├── hardware/
│   │   │   │   └── HardwareProfiler.kt    # Hardware check utility
│   │   │   ├── model/
│   │   │   │   ├── ModelConfig.kt         # Model configuration
│   │   │   │   ├── IModelHub.kt           # Model Hub interface
│   │   │   │   └── DefaultModelsProvider.kt
│   │   │   └── jni/
│   │   │       ├── OfflineAILib.kt
│   │   │       └── CpuFeatures.kt
│   │   ├── engine/
│   │   │   ├── WhisperCppEngine.kt        # Whisper JNI wrapper
│   │   │   └── LlamaCppEngine.kt          # Llama JNI wrapper
│   │   └── ui/
│   │       ├── MainActivity.kt
│   │       └── theme/
│   │           └── Theme.kt
│   ├── cpp/
│   │   ├── CMakeLists.txt                 # CMake build config
│   │   ├── jni_interface.cpp              # JNI entry point
│   │   ├── whisper_jni.cpp                # Whisper JNI bindings
│   │   ├── llama_jni.cpp                  # Llama JNI bindings
│   │   └── cpu_features.cpp               # CPU feature detection
│   ├── res/                               # Resources
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

## Model mục tiêu

| Loại | Model | Format | Kích thước | RAM yêu cầu |
|------|-------|--------|------------|-------------|
| STT | Whisper Tiny | GGUF | ~75MB | ~200MB |
| STT | Whisper Base | GGUF | ~142MB | ~400MB |
| Translation | MarianMT (EN↔VI) | ONNX | ~50MB | ~200MB |
| LLM | Qwen2.5-0.5B-Instruct | GGUF 4-bit | ~400MB | ~1GB |
| LLM | Qwen2.5-1.5B-Instruct | GGUF 4-bit | ~950MB | ~2GB |

## Quy tắc phần cứng (Hardware-Aware Rules)

```kotlin
// Trước khi tải model:
if (modelSize > 500MB && availableRam < 800MB) → BLOCK + WARN
if (modelSize > 1GB && availableRam < 1.5GB) → BLOCK + WARN

// Trước khi chạy model:
if (availableRam < estimatedMemory * 1.2) → BLOCK + WARN
if (isLowMemory()) → BLOCK + WARN
```

## Cơ chế Load-on-Demand & Active Unload

```kotlin
// Khi chuyển từ chế độ Dịch → Tóm tắt:
suspend fun switchToSummarize() {
    // 1. Unload TẤT CẢ engine đang active
    aiEngineManager.unloadAllEngines()
    
    // 2. Kiểm tra phần cứng
    val hwStatus = aiEngineManager.getHardwareStatus()
    
    // 3. Nạp engine mới
    val summarizer = aiEngineManager.getSummarizer(factory, modelConfig)
}
```

## Bước tiếp theo (TODO)

- [ ] Triển khai ModelHub (download từ Hugging Face, WorkManager)
- [ ] Triển khai WhisperCppEngine (hoàn thiện JNI bindings)
- [ ] Triển khai MarianTranslator (ONNX Runtime)
- [ ] Triển khai QwenSummarizer (Llama.cpp JNI)
- [ ] Triển khai MLKitOCREngine
- [ ] UI: Conversation Screen (Compose)
- [ ] UI: Summarize Screen
- [ ] UI: OCR Screen với Overlay
- [ ] UI: Model Hub Screen
- [ ] Room Database (lưu lịch sử)
- [ ] Permission handling
- [ ] Testing

## Yêu cầu hệ thống

- **Android**: 8.0+ (API 26)
- **RAM tối thiểu**: 6GB
- **CPU**: arm64-v8a (khuyến nghị)
- **Storage**: 2GB trống (cho models)

## Tech Stack

- **UI**: Jetpack Compose, Material 3
- **Architecture**: MVVM, Strategy Pattern
- **AI Engine**: whisper.cpp, llama.cpp (JNI/C++)
- **Translation**: ONNX Runtime Mobile
- **OCR**: Google ML Kit Vision
- **Background**: WorkManager
- **Database**: Room

## License

TBD
