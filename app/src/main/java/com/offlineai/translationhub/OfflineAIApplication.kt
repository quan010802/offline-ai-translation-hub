package com.offlineai.translationhub

import android.app.Application
import android.util.Log
import com.offlineai.translationhub.core.hardware.HardwareProfiler
import com.offlineai.translationhub.core.jni.OfflineAILib

/**
 * Application class - Khởi tạo các singleton và cấu hình toàn cục
 */
class OfflineAIApplication : Application() {
    
    companion object {
        private const val TAG = "OfflineAIApplication"
        
        @Volatile
        private lateinit var INSTANCE: OfflineAIApplication
        
        fun getInstance(): OfflineAIApplication {
            return INSTANCE
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
        
        Log.d(TAG, "=== Offline AI Translation Hub Starting ===")
        
        // Khởi tạo Hardware Profiler
        val profiler = HardwareProfiler.getInstance(this)
        profiler.printHardwareInfo()
        
        // Kiểm tra native library
        try {
            val version = OfflineAILib.getVersion()
            val hasNeon = OfflineAILib.hasNeonSupport()
            Log.d(TAG, "Native Library loaded: version=$version, neon=$hasNeon")
        } catch (e: UnsatisfiedLinkError) {
            Log.e(TAG, "Failed to load native library", e)
        }
        
        Log.d(TAG, "=== Application initialized ===")
    }
    
    override fun onTerminate() {
        super.onTerminate()
        Log.d(TAG, "Application terminating - cleaning up")
    }
    
    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "System low memory warning!")
        // TODO: Giải phóng các engine không cần thiết
    }
    
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        when (level) {
            TRIM_MEMORY_RUNNING_CRITICAL,
            TRIM_MEMORY_BACKGROUND,
            TRIM_MEMORY_MODERATE,
            TRIM_MEMORY_COMPLETE -> {
                Log.w(TAG, "Trim memory level: $level - releasing unused resources")
                // TODO: Gọi AIEngineManager.unloadAllEngines() nếu cần
            }
        }
    }
}
