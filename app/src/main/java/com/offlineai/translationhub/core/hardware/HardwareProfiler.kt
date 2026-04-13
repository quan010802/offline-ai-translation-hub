package com.offlineai.translationhub.core.hardware

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.Log
import java.io.BufferedReader
import java.io.File
import java.io.FileReader

/**
 * Hardware Profiler - Singleton kiểm tra thông tin phần cứng
 * 
 * Chức năng:
 * - Kiểm tra RAM tổng và RAM khả dụng
 * - Kiểm tra dung lượng bộ nhớ trống
 * - Phát hiện kiến trúc CPU (arm64-v8a, armeabi-v7a, x86_64)
 * - Đưa ra cảnh báo trước khi tải/chạy model
 */
class HardwareProfiler private constructor(context: Context) {
    
    companion object {
        private const val TAG = "HardwareProfiler"
        
        // Ngưỡng bộ nhớ (bytes)
        private const val THRESHOLD_MODEL_500MB = 500L * 1024 * 1024
        private const val THRESHOLD_MODEL_1GB = 1024L * 1024 * 1024
        private const val REQUIRED_RAM_FOR_500MB = 800L * 1024 * 1024
        private const val REQUIRED_RAM_FOR_1GB = 1500L * 1024 * 1024
        
        // RAM tối thiểu để chạy ứng dụng (6GB theo yêu cầu)
        private const val MINIMUM_TOTAL_RAM = 6L * 1024 * 1024 * 1024
        
        @Volatile
        private var INSTANCE: HardwareProfiler? = null
        
        /**
         * Singleton instance
         */
        fun getInstance(context: Context): HardwareProfiler {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: HardwareProfiler(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    private val activityManager: ActivityManager = 
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    
    private val memoryInfo = ActivityManager.MemoryInfo()
    
    // Cache thông tin
    private var _totalRam: Long = 0
    private var _cpuArchitecture: String = ""
    private var _supportedAbis: Array<String> = emptyArray()
    
    init {
        _totalRam = getTotalRam()
        _supportedAbis = getSupportedAbis()
        _cpuArchitecture = detectCpuArchitecture()
        
        Log.d(TAG, "=== Hardware Profile ===")
        Log.d(TAG, "Total RAM: ${formatBytes(_totalRam)}")
        Log.d(TAG, "CPU Architecture: $_cpuArchitecture")
        Log.d(TAG, "Supported ABIs: ${_supportedAbis.joinToString()}")
        Log.d(TAG, "========================")
    }
    
    // ========================================================================
    // RAM INFO
    // ========================================================================
    
    /**
     * Tổng RAM của thiết bị
     */
    fun getTotalRam(): Long {
        if (_totalRam > 0) return _totalRam
        
        // Cách 1: Đọc từ /proc/meminfo
        try {
            BufferedReader(FileReader("/proc/meminfo")).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.startsWith("MemTotal")) {
                        val parts = line!!.split("\\s+".toRegex())
                        // Giá trị trong /proc/meminfo là kB
                        return (parts[1].toLong() * 1024).also { _totalRam = it }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read /proc/meminfo", e)
        }
        
        // Cách 2: Dùng ActivityManager
        _totalRam = try {
            val info = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(info)
            // info.totalMem chỉ có từ API 16
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                info.totalMem
            } else {
                0L
            }
        } catch (e: Exception) {
            0L
        }
        
        return _totalRam
    }
    
    /**
     * RAM khả dụng hiện tại
     */
    fun getAvailableRam(): Long {
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.availMem
    }
    
    /**
     * RAM thấp ngưỡng (thiết bị đang thiếu RAM)
     */
    fun isLowMemory(): Boolean {
        activityManager.getMemoryInfo(memoryInfo)
        return memoryInfo.lowMemory
    }
    
    /**
     * Phần trăm RAM đang sử dụng
     */
    fun getRamUsagePercent(): Float {
        val total = getTotalRam()
        if (total == 0L) return 100f
        val available = getAvailableRam()
        return ((total - available).toFloat() / total.toFloat()) * 100f
    }
    
    // ========================================================================
    // STORAGE INFO
    // ========================================================================
    
    /**
     * Dung lượng lưu trữ khả dụng (internal storage)
     */
    fun getAvailableStorage(): Long {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                stat.availableBytes
            } else {
                @Suppress("DEPRECATION")
                stat.availableBlocks.toLong() * stat.blockSize.toLong()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get available storage", e)
            0L
        }
    }
    
    /**
     * Tổng dung lượng lưu trữ
     */
    fun getTotalStorage(): Long {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                stat.totalBytes
            } else {
                @Suppress("DEPRECATION")
                stat.blockCount.toLong() * stat.blockSize.toLong()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get total storage", e)
            0L
        }
    }
    
    // ========================================================================
    // CPU ARCHITECTURE
    // ========================================================================
    
    /**
     * Kiến trúc CPU chính
     */
    fun getCpuArchitecture(): String {
        return _cpuArchitecture
    }
    
    /**
     * Danh sách ABI được hỗ trợ
     */
    fun getSupportedAbis(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Build.SUPPORTED_ABIS
        } else {
            arrayOf(Build.CPU_ABI, Build.CPU_ABI2)
        }
    }
    
    /**
     * Kiểm tra có hỗ trợ arm64 không
     */
    fun isArm64Supported(): Boolean {
        return _supportedAbis.any { it.equals("arm64-v8a", ignoreCase = true) }
    }
    
    /**
     * Kiểm tra có hỗ trợ NEON (SIMD cho ARM) không
     */
    fun isNeonSupported(): Boolean {
        return try {
            val features = readCpuFeatures()
            features.contains("neon") || features.contains("asimd")
        } catch (e: Exception) {
            false
        }
    }
    
    private fun readCpuFeatures(): String {
        val sb = StringBuilder()
        BufferedReader(FileReader("/proc/cpuinfo")).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                if (line!!.startsWith("Features")) {
                    sb.append(line)
                    break
                }
            }
        }
        return sb.toString().lowercase()
    }
    
    private fun detectCpuArchitecture(): String {
        val abis = getSupportedAbis()
        return when {
            abis.any { it.contains("arm64") } -> "arm64-v8a"
            abis.any { it.contains("arm") } -> "armeabi-v7a"
            abis.any { it.contains("x86_64") } -> "x86_64"
            abis.any { it.contains("x86") } -> "x86"
            else -> System.getProperty("os.arch") ?: "unknown"
        }
    }
    
    // ========================================================================
    // MODEL COMPATIBILITY CHECKS
    // ========================================================================
    
    /**
     * Kiểm tra xem có thể tải model này không
     * @param modelSizeBytes Kích thước model (bytes)
     * @return Kết quả kiểm tra
     */
    fun canDownloadModel(modelSizeBytes: Long): ModelCompatibilityResult {
        val availableStorage = getAvailableStorage()
        val availableRam = getAvailableRam()
        val warnings = mutableListOf<String>()
        var canDownload = true
        
        // Kiểm tra bộ nhớ lưu trữ
        if (availableStorage < modelSizeBytes * 1.5) {
            canDownload = false
            warnings.add("Không đủ bộ nhớ lưu trữ. Cần ít nhất ${formatBytes((modelSizeBytes * 1.5).toLong())}")
        }
        
        // Kiểm tra RAM theo quy tắc phần cứng
        when {
            modelSizeBytes > THRESHOLD_MODEL_1GB -> {
                if (availableRam < REQUIRED_RAM_FOR_1GB) {
                    canDownload = false
                    warnings.add(
                        "Model >1GB cần ít nhất ${formatBytes(REQUIRED_RAM_FOR_1GB)} RAM khả dụng. " +
                        "Hiện tại: ${formatBytes(availableRam)}"
                    )
                }
            }
            modelSizeBytes > THRESHOLD_MODEL_500MB -> {
                if (availableRam < REQUIRED_RAM_FOR_500MB) {
                    canDownload = false
                    warnings.add(
                        "Model >500MB cần ít nhất ${formatBytes(REQUIRED_RAM_FOR_500MB)} RAM khả dụng. " +
                        "Hiện tại: ${formatBytes(availableRam)}"
                    )
                }
            }
        }
        
        // Cảnh báo nếu tổng RAM thấp
        if (getTotalRam() < MINIMUM_TOTAL_RAM) {
            warnings.add(
                "Thiết bị có ${formatBytes(getTotalRam())} RAM. " +
                "Khuyến nghị tối thiểu ${formatBytes(MINIMUM_TOTAL_RAM)} để chạy model AI."
            )
        }
        
        return ModelCompatibilityResult(
            canDownload = canDownload,
            warnings = warnings,
            availableRam = availableRam,
            availableStorage = availableStorage
        )
    }
    
    /**
     * Kiểm tra xem có thể chạy model này không
     * @param estimatedMemoryUsage Bộ nhớ ước lượng model cần (bytes)
     * @return Kết quả kiểm tra
     */
    fun canRunModel(estimatedMemoryUsage: Long): ModelCompatibilityResult {
        val availableRam = getAvailableRam()
        val warnings = mutableListOf<String>()
        var canRun = true
        
        // Cần RAM khả dụng > estimated memory + buffer 20%
        val requiredRam = (estimatedMemoryUsage * 1.2).toLong()
        
        if (availableRam < requiredRam) {
            canRun = false
            warnings.add(
                "Không đủ RAM để chạy model. Cần: ${formatBytes(requiredRam)}, " +
                "Khả dụng: ${formatBytes(availableRam)}"
            )
        }
        
        // Kiểm tra low memory
        if (isLowMemory()) {
            canRun = false
            warnings.add("Thiết bị đang trong tình trạng thiếu RAM nghiêm trọng")
        }
        
        return ModelCompatibilityResult(
            canDownload = canRun,
            warnings = warnings,
            availableRam = availableRam,
            availableStorage = getAvailableStorage()
        )
    }
    
    /**
     * Kiểm tra nhanh trước khi cho phép tải model
     */
    fun getDownloadRecommendation(modelSizeBytes: Long): DownloadRecommendation {
        val result = canDownloadModel(modelSizeBytes)
        
        return when {
            !result.canDownload -> DownloadRecommendation.BLOCKED
            result.warnings.isNotEmpty() -> DownloadRecommendation.WARN
            else -> DownloadRecommendation.OK
        }
    }
    
    // ========================================================================
    // UTILITIES
    // ========================================================================
    
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024 * 1024 -> String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024L * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024))
            bytes >= 1024 -> String.format("%.2f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
    
    /**
     * In thông tin phần cứng ra log (cho debug)
     */
    fun printHardwareInfo() {
        Log.d(TAG, "=== Detailed Hardware Info ===")
        Log.d(TAG, "Total RAM: ${formatBytes(getTotalRam())}")
        Log.d(TAG, "Available RAM: ${formatBytes(getAvailableRam())}")
        Log.d(TAG, "RAM Usage: ${String.format("%.1f", getRamUsagePercent())}%")
        Log.d(TAG, "Low Memory: ${isLowMemory()}")
        Log.d(TAG, "Available Storage: ${formatBytes(getAvailableStorage())}")
        Log.d(TAG, "Total Storage: ${formatBytes(getTotalStorage())}")
        Log.d(TAG, "CPU Architecture: $_cpuArchitecture")
        Log.d(TAG, "Supported ABIs: ${_supportedAbis.joinToString()}")
        Log.d(TAG, "NEON Support: ${isNeonSupported()}")
        Log.d(TAG, "================================")
    }
}

/**
 * Kết quả kiểm tra tương thích model
 */
data class ModelCompatibilityResult(
    val canDownload: Boolean,
    val warnings: List<String>,
    val availableRam: Long,
    val availableStorage: Long
) {
    val hasWarnings: Boolean
        get() = warnings.isNotEmpty()
}

/**
 * Khuyến nghị tải xuống
 */
enum class DownloadRecommendation {
    OK,         // Có thể tải
    WARN,       // Có thể tải nhưng cần cảnh báo
    BLOCKED     // Chặn tải
}
