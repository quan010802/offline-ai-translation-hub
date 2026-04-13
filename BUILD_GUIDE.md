# Hướng dẫn cài đặt Android Studio và Build APK

## Bước 1: Tải và cài đặt Android Studio

### 1.1 Tải Android Studio
1. Truy cập: https://developer.android.com/studio
2. Click **"Download Android Studio"**
3. Chấp nhận điều khoản → Download

### 1.2 Cài đặt
1. Chạy file `.exe` vừa tải
2. Next → Next → Install
3. Để mặc định đường dẫn cài đặt
4. Đợi quá trình cài đặt hoàn tất

### 1.3 Setup ban đầu
1. Mở Android Studio lần đầu
2. Chọn **"Do not import settings"**
3. Chọn **Standard** setup
4. Chọn theme (Light/Dark) → Next
5. Đợi Android Studio tải SDK components (~2-5GB)

---

## Bước 2: Cài đặt NDK và CMake (cho JNI/C++)

### 2.1 Mở SDK Manager
1. Mở Android Studio
2. **Tools** → **SDK Manager**
3. Chuyển sang tab **SDK Tools**

### 2.2 Cài đặt components cần thiết
Tick chọn các mục sau:
- [x] **NDK (Side by side)** - Version mới nhất
- [x] **CMake** - Version 3.22.1 hoặc mới hơn
- [x] **Android SDK Build-Tools** - Version 34.0.0

→ Click **Apply** → Đợi tải và cài đặt

---

## Bước 3: Import project

### 3.1 Copy source code
1. Copy toàn bộ thư mục project vào vị trí mong muốn
2. Đảm bảo cấu trúc thư mục như sau:
```
AI translate app/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/
│           ├── cpp/
│           └── res/
└── README.md
```

### 3.2 Open project trong Android Studio
1. **File** → **Open**
2. Chọn thư mục gốc của project (chứa `settings.gradle.kts`)
3. Click **OK**
4. Đợi Gradle sync hoàn tất (~2-10 phút lần đầu)

---

## Bước 4: Clone whisper.cpp và llama.cpp (Submodules)

Mở **Terminal** trong Android Studio (View → Tool Windows → Terminal):

```bash
cd app/src/main/cpp

# Clone whisper.cpp
git clone https://github.com/ggerganov/whisper.cpp.git

# Clone llama.cpp
git clone https://github.com/ggerganov/llama.cpp.git
```

---

## Bước 5: Tải model test (tùy chọn)

Để test thật, bạn cần tải model Whisper Tiny:

```bash
cd app/src/main/cpp/whisper.cpp

# Tải model Tiny (75MB)
curl -L "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin" -o models/ggml-tiny.bin
```

Hoặc tải thủ công từ: https://huggingface.co/ggerganov/whisper.cpp

---

## Bước 6: Build APK

### 6.1 Build debug APK (nhanh, để test)
1. **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. Đợi build hoàn tất (~2-5 phút)
3. APK sẽ nằm ở: `app/build/outputs/apk/debug/app-debug.apk`

### 6.2 Build release APK (tối ưu, để phát hành)
1. **Build** → **Generate Signed Bundle / APK**
2. Chọn **APK** → Next
3. Tạo keystore mới (hoặc dùng existing)
4. Chọn **release** build variant
5. Click **Finish**

---

## Bước 7: Cài APK lên thiết bị

### 7.1 Qua USB
1. Bật **Developer Options** trên điện thoại:
   - **Settings** → **About phone** → Tap 7 lần vào **Build number**
2. Bật **USB Debugging**:
   - **Settings** → **Developer options** → **USB debugging**
3. Cắm điện thoại vào máy tính
4. Trong Android Studio, chọn device → Click **Run** (▶)

### 7.2 Cài thủ công
1. Copy file `app-debug.apk` vào điện thoại
2. Mở file trên điện thoại
3. Cho phép cài từ nguồn không xác định
4. Cài đặt

---

## Xử lý lỗi thường gặp

### Lỗi: "NDK not found"
```
→ File → Project Structure → SDK Location
→ Đặt NDK path: C:\Users\[Username]\AppData\Local\Android\Sdk\ndk\[version]
```

### Lỗi: "CMake not found"
```
→ Tools → SDK Manager → SDK Tools
→ Đảm bảo CMake đã được tick và cài đặt
```

### Lỗi: "Gradle sync failed"
```
→ File → Invalidate Caches → Invalidate and Restart
→ Đợi Gradle sync lại
```

### Lỗi: "SDK location not found"
Tạo file `local.properties` trong thư mục gốc:
```
sdk.dir=C\:\\Users\\[Username]\\AppData\\Local\\Android\\Sdk
```

### Lỗi: "Build failed - whisper.h not found"
```
→ Đảm bảo đã clone whisper.cpp vào app/src/main/cpp/
→ Build → Clean Project
→ Build → Rebuild Project
```

---

## Yêu cầu hệ thống

| Thành phần | Yêu cầu |
|------------|---------|
| RAM | 8GB+ (khuyến nghị 16GB) |
| Storage | 10GB trống tối thiểu |
| OS | Windows 10/11 (64-bit) |
| JDK | Bundled với Android Studio |

---

## Kiểm tra build thành công

Sau khi build, bạn sẽ thấy:
```
BUILD SUCCESSFUL in Xs
APK(s) generated successfully:
  app\build\outputs\apk\debug\app-debug.apk
```

File APK có thể cài lên thiết bị Android 8.0+ (API 26+).
