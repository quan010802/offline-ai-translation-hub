# CMakeLists.txt cho Offline AI Translation Hub
# Tích hợp whisper.cpp và llama.cpp qua JNI

cmake_minimum_required(VERSION 3.22.1)
project("offlineai")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# ============================================================================
# WHISPER.CPP INTEGRATION (Speech-to-Text)
# ============================================================================
# Thêm whisper.cpp source (cần clone submodule hoặc copy source vào)
set(WHISPER_DIR ${CMAKE_CURRENT_SOURCE_DIR}/whisper.cpp)
set(WHISPER_SOURCES
    ${WHISPER_DIR}/src/whisper.cpp
    ${WHISPER_DIR}/ggml/src/ggml.c
    ${WHISPER_DIR}/ggml/src/ggml-alloc.c
    ${WHISPER_DIR}/ggml/src/ggml-backend.c
    ${WHISPER_DIR}/ggml/src/ggml-quants.c
    ${WHISPER_DIR}/ggml/src/ggml-aarch64.c
)

# Tạo thư viện whisper
add_library(whisper STATIC ${WHISPER_SOURCES})

target_include_directories(whisper
    PUBLIC
        ${WHISPER_DIR}/include
        ${WHISPER_DIR}/ggml/include
    PRIVATE
        ${WHISPER_DIR}/src
        ${WHISPER_DIR}/ggml/src
)

target_compile_options(whisper PRIVATE
    -O3
    -ffast-math
    -fPIC
)

# ============================================================================
# LLAMA.CPP INTEGRATION (LLM cho tóm tắt)
# ============================================================================
set(LLAMA_DIR ${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp)
set(LLAMA_SOURCES
    ${LLAMA_DIR}/src/llama.cpp
    ${LLAMA_DIR}/src/llama-vocab.cpp
    ${LLAMA_DIR}/src/llama-grammar.cpp
    ${LLAMA_DIR}/src/llama-sampling.cpp
    ${LLAMA_DIR}/src/unicode.cpp
    ${LLAMA_DIR}/src/unicode-data.cpp
    ${LLAMA_DIR}/ggml/src/ggml.c
    ${LLAMA_DIR}/ggml/src/ggml-alloc.c
    ${LLAMA_DIR}/ggml/src/ggml-backend.cpp
    ${LLAMA_DIR}/ggml/src/ggml-quants.c
    ${LLAMA_DIR}/ggml/src/ggml-aarch64.c
    ${LLAMA_DIR}/ggml/src/ggml-threading.cpp
)

# Tạo thư viện llama
add_library(llama STATIC ${LLAMA_SOURCES})

target_include_directories(llama
    PUBLIC
        ${LLAMA_DIR}/include
        ${LLAMA_DIR}/ggml/include
    PRIVATE
        ${LLAMA_DIR}/src
        ${LLAMA_DIR}/ggml/src
)

target_compile_options(llama PRIVATE
    -O3
    -ffast-math
    -fPIC
)

# ============================================================================
# JNI NATIVE LIBRARY
# ============================================================================
set(NATIVE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/jni_interface.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/whisper_jni.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/llama_jni.cpp
)

add_library(
    offlineai_native
    SHARED
    ${NATIVE_SOURCES}
)

target_include_directories(offlineai_native
    PRIVATE
        ${WHISPER_DIR}/include
        ${LLAMA_DIR}/include
)

target_link_libraries(offlineai_native
    PRIVATE
        whisper
        llama
        android
        log
)

# Link thư viện log Android
find_library(log-lib log)
target_link_libraries(offlineai_native PRIVATE ${log-lib})

# ============================================================================
# CPU FEATURES DETECTION
# ============================================================================
# Thêm source phát hiện CPU features (NEON, FP16, v.v.)
set(CPU_FEATURES_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/cpu_features.cpp
)

add_library(cpu_features STATIC ${CPU_FEATURES_SOURCES})
target_include_directories(cpu_features PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})
target_link_libraries(cpu_features android)

# ============================================================================
# BUILD FLAGS CHO TỐI ƯU ARM64
# ============================================================================
if(${ANDROID_ABI} STREQUAL "arm64-v8a")
    message(STATUS "Building for arm64-v8a with NEON optimizations")
    target_compile_options(whisper PRIVATE -march=armv8-a+fp+simd)
    target_compile_options(llama PRIVATE -march=armv8-a+fp+simd)
elseif(${ANDROID_ABI} STREQUAL "armeabi-v7a")
    message(STATUS "Building for armeabi-v7a with NEON")
    target_compile_options(whisper PRIVATE -mfpu=neon)
    target_compile_options(llama PRIVATE -mfpu=neon)
endif()
