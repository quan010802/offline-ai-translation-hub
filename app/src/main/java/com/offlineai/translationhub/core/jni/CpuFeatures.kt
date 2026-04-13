package com.offlineai.translationhub.core.jni

/**
 * Kotlin wrapper cho CPU features detection
 */
object CpuFeatures {
    
    init {
        System.loadLibrary("offlineai_native")
    }
    
    /**
     * Kiểm tra CPU có hỗ trợ NEON/SIMD không
     */
    external fun hasNeon(): Boolean
    
    /**
     * Kiểm tra CPU có hỗ trợ FP16 (half-precision float) không
     */
    external fun hasFp16(): Boolean
    
    /**
     * Kiểm tra CPU có hỗ trợ DOTPROD (matrix multiplication) không
     */
    external fun hasDotProd(): Boolean
    
    /**
     * Lấy tên phần cứng CPU
     */
    external fun getHardwareName(): String
    
    /**
     * Lấy số lượng CPU cores
     */
    external fun getCpuCoreCount(): Int
    
    /**
     * Lấy thông tin CPU đầy đủ
     */
    fun getCpuInfo(): CpuInfo {
        return CpuInfo(
            hardwareName = getHardwareName(),
            coreCount = getCpuCoreCount(),
            hasNeon = hasNeon(),
            hasFp16 = hasFp16(),
            hasDotProd = hasDotProd()
        )
    }
}

/**
 * Thông tin CPU
 */
data class CpuInfo(
    val hardwareName: String,
    val coreCount: Int,
    val hasNeon: Boolean,
    val hasFp16: Boolean,
    val hasDotProd: Boolean
) {
    val optimizedForAI: Boolean
        get() = hasNeon && (hasFp16 || hasDotProd)
    
    fun toFormattedString(): String {
        return buildString {
            appendLine("=== CPU Information ===")
            appendLine("Hardware: $hardwareName")
            appendLine("Cores: $coreCount")
            appendLine("NEON/SIMD: ${if (hasNeon) "Yes" else "No"}")
            appendLine("FP16: ${if (hasFp16) "Yes" else "No"}")
            appendLine("DOTPROD: ${if (hasDotProd) "Yes" else "No"}")
            appendLine("AI Optimized: ${if (optimizedForAI) "Yes" else "No"}")
            appendLine("=========================")
        }
    }
}
