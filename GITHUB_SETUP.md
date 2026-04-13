# Hướng dẫn tạo GitHub Repository và Push Source Code

> **LƯU Ý:** Máy này chưa cài Git. Bạn cần cài Git trước (xem Bước 1.5).

## Bước 1: Cài đặt Git và tạo GitHub Repository

### 1.5 Tải và cài đặt Git (BẮT BUỘC)
1. Truy cập: https://git-scm.com/download/win
2. Tải **64-bit Git for Windows Setup**
3. Chạy file `.exe`, Next → Next → Install
4. Sau khi cài xong, mở **Command Prompt** mới và kiểm tra:
   ```bash
   git --version
   ```
   Nếu hiển thị version → Git đã cài thành công

### 1.6 Cấu hình Git
```bash
git config --global user.name "Your Name"
git config --global user.email "your-email@example.com"
```

## Bước 2: Tạo GitHub Repository

### 1.1 Đăng nhập GitHub
1. Truy cập: https://github.com
2. Đăng nhập (hoặc đăng ký nếu chưa có tài khoản)

### 1.2 Tạo repository mới
1. Click **"+"** (góc phải trên) → **New repository**
2. Điền thông tin:
   - **Repository name**: `offline-ai-translation-hub`
   - **Description**: `Offline AI Translation Hub - Android app with on-device AI (Whisper, Llama, MarianMT)`
   - **Public** hoặc **Private** (tùy chọn)
   - ❌ **KHÔNG** tick "Add a README file" (đã có README.md trong project)
   - ❌ **KHÔNG** tick "Add .gitignore" (đã có .gitignore trong project)
3. Click **Create repository**

### 1.3 Copy URL repository
Sau khi tạo, GitHub sẽ hiển thị URL dạng:
```
https://github.com/[your-username]/offline-ai-translation-hub.git
```

---

## Bước 3: Push code lên GitHub

### 4.1 Mở terminal trong thư mục project
```bash
cd "C:\Users\Administrator\Desktop\AI translate app"
```

### 4.2 Khởi tạo Git repository
```bash
git init
```

### 4.3 Thêm remote
```bash
git remote add origin https://github.com/[your-username]/offline-ai-translation-hub.git
```
**Thay `[your-username]` bằng username GitHub của bạn**

### 4.4 Thêm files và commit
```bash
git add .
git commit -m "Initial commit: Offline AI Translation Hub architecture"
```

### 4.5 Push lên GitHub
```bash
git branch -M main
git push -u origin main
```

### 4.6 Xác thực GitHub
Nếu được yêu cầu đăng nhập:
- Trình duyệt sẽ mở GitHub login
- Nhập username/password hoặc dùng GitHub CLI
- Hoặc dùng **Personal Access Token** thay cho password

---

## Bước 5: Tạo Personal Access Token (nếu cần)

### 5.1 Tạo token
1. GitHub → **Settings** → **Developer settings** → **Personal access tokens** → **Tokens (classic)**
2. Click **Generate new token (classic)**
3. Điền:
   - **Note**: `Android Studio`
   - **Expiration**: 90 days (hoặc No expiration)
   - Tick: **repo** (toàn quyền)
4. Click **Generate token**
5. **COPY token ngay** (sẽ không hiển thị lại)

### 5.2 Dùng token khi push
```bash
git push https://[your-username]:[TOKEN]@github.com/[your-username]/offline-ai-translation-hub.git main
```

---

## Bước 6: Kiểm tra

1. Mở trình duyệt → Truy cập: `https://github.com/[your-username]/offline-ai-translation-hub`
2. Kiểm tra các files đã được push lên

---

## Clone repository để sử dụng ở máy khác

```bash
git clone https://github.com/[your-username]/offline-ai-translation-hub.git
cd offline-ai-translation-hub

# Clone submodules
cd app/src/main/cpp
git clone https://github.com/ggerganov/whisper.cpp.git
git clone https://github.com/ggerganov/llama.cpp.git
```

---

## Cấu trúc repository sau khi push

```
offline-ai-translation-hub/
├── .gitignore
├── README.md
├── BUILD_GUIDE.md
├── GITHUB_SETUP.md          ← File này
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/offlineai/translationhub/
│       │   ├── OfflineAIApplication.kt
│       │   ├── core/
│       │   │   ├── ai/
│       │   │   │   ├── ISpeechRecognizer.kt
│       │   │   │   ├── ITranslator.kt
│       │   │   │   ├── ISummarizer.kt
│       │   │   │   └── IOCREngine.kt
│       │   │   ├── engine/
│       │   │   │   └── AIEngineManager.kt
│       │   │   ├── hardware/
│       │   │   │   └── HardwareProfiler.kt
│       │   │   ├── model/
│       │   │   │   ├── ModelConfig.kt
│       │   │   │   ├── IModelHub.kt
│       │   │   │   └── DefaultModelsProvider.kt
│       │   │   └── jni/
│       │   │       ├── OfflineAILib.kt
│       │   │       └── CpuFeatures.kt
│       │   ├── engine/
│       │   │   ├── WhisperCppEngine.kt
│       │   │   └── LlamaCppEngine.kt
│       │   └── ui/
│       │       ├── MainActivity.kt
│       │       └── theme/
│       │           └── Theme.kt
│       ├── cpp/
│       │   ├── CMakeLists.txt
│       │   ├── jni_interface.cpp
│       │   ├── whisper_jni.cpp
│       │   ├── llama_jni.cpp
│       │   └── cpu_features.cpp
│       └── res/
│           ├── values/
│           │   ├── strings.xml
│           │   └── themes.xml
│           └── xml/
│               ├── backup_rules.xml
│               └── data_extraction_rules.xml
└── GITHUB_SETUP.md
```

---

## GitHub Actions CI/CD (Tùy chọn - Bước nâng cao)

Để tự động build APK mỗi khi push code, tạo file `.github/workflows/build.yml`:

```yaml
name: Android Build

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v4

    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: gradle

    - name: Grant execute permission for gradlew
      run: chmod +x gradlew

    - name: Build with Gradle
      run: ./gradlew assembleDebug

    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: app-debug
        path: app/build/outputs/apk/debug/app-debug.apk
```

---

## License

Thêm file `LICENSE` nếu muốn:
```bash
# MIT License
curl -o LICENSE https://raw.githubusercontent.com/licenses/mit/master/LICENSE
```
