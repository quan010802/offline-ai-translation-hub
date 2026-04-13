# Quick Start - Offline AI Translation Hub

## Tổng quan 3 bước

| Bước | Thời gian | Mô tả |
|------|-----------|-------|
| 1. Cài Git | 2 phút | Tải từ git-scm.com |
| 2. Tạo GitHub Repo | 3 phút | Tạo repo trên github.com |
| 3. Push code | 2 phút | git init, add, commit, push |

---

## Bước 1: Cài Git

1. Tải: https://git-scm.com/download/win → **64-bit Git for Windows Setup**
2. Cài đặt: Next → Next → Install
3. Mở **Command Prompt** mới:
   ```bash
   git --version
   git config --global user.name "Your Name"
   git config --global user.email "your-email@example.com"
   ```

---

## Bước 2: Tạo GitHub Repository

1. Truy cập: https://github.com → Đăng nhập
2. Click **+** → **New repository**
3. Đặt tên: `offline-ai-translation-hub`
4. **KHÔNG** tick "Add README" và "Add .gitignore"
5. Click **Create repository**
6. Copy URL: `https://github.com/[your-username]/offline-ai-translation-hub.git`

---

## Bước 3: Push code

Mở **Command Prompt** trong thư mục project:

```bash
cd "C:\Users\Administrator\Desktop\AI translate app"

git init
git add .
git commit -m "Initial commit: Offline AI Translation Hub"
git branch -M main
git remote add origin https://github.com/[your-username]/offline-ai-translation-hub.git
git push -u origin main
```

**Thay `[your-username]` bằng username GitHub của bạn**

---

## Bước 4: Clone và Build (ở máy khác)

```bash
# Clone repository
git clone https://github.com/[your-username]/offline-ai-translation-hub.git
cd offline-ai-translation-hub

# Clone C++ submodules
cd app/src/main/cpp
git clone https://github.com/ggerganov/whisper.cpp.git
git clone https://github.com/ggerganov/llama.cpp.git
cd ../../../../..

# Mở Android Studio → Open project → Build APK
```

---

## File quan trọng trong project

| File | Mô tả |
|------|-------|
| `README.md` | Kiến trúc tổng thể |
| `BUILD_GUIDE.md` | Hướng dẫn cài Android Studio + build APK |
| `GITHUB_SETUP.md` | Hướng dẫn chi tiết push lên GitHub |
| `QUICK_START.md` | File này - tóm tắt nhanh |

---

## Cấu trúc source code

```
├── .gitignore                    # Git ignore rules
├── app/
│   ├── build.gradle.kts          # App dependencies (ONNX, ML Kit, Compose)
│   ├── src/main/
│   │   ├── cpp/                  # JNI/C++ code
│   │   │   ├── CMakeLists.txt    # CMake config
│   │   │   ├── jni_interface.cpp
│   │   │   ├── whisper_jni.cpp
│   │   │   ├── llama_jni.cpp
│   │   │   └── cpu_features.cpp
│   │   ├── java/.../
│   │   │   ├── core/
│   │   │   │   ├── ai/           # Strategy Pattern Interfaces
│   │   │   │   ├── engine/       # AIEngineManager
│   │   │   │   ├── hardware/     # HardwareProfiler
│   │   │   │   ├── model/        # Model Config & Hub
│   │   │   │   └── jni/          # JNI wrappers
│   │   │   └── engine/           # Whisper/Llama engines
│   │   └── AndroidManifest.xml
│   └── proguard-rules.pro
└── build.gradle.kts              # Root build config
```

---

## Xử lý lỗi thường gặp

### Lỗi: "git is not recognized"
→ Git chưa cài hoặc chưa mở CMD mới sau khi cài
→ Tải lại từ https://git-scm.com/download/win

### Lỗi: "remote origin already exists"
→ Đã có remote cũ, xóa và thêm lại:
```bash
git remote remove origin
git remote add origin [URL]
```

### Lỗi: "Authentication failed"
→ Dùng **Personal Access Token** thay cho password
→ Tạo token tại: GitHub → Settings → Developer settings → Personal access tokens

### Lỗi: "Permission denied"
→ Chạy Command Prompt với **Run as Administrator**
