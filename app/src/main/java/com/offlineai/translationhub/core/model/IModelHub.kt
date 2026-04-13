package com.offlineai.translationhub.core.model

import kotlinx.coroutines.flow.Flow

/**
 * Interface cho Model Hub - Quản lý tải và lưu trữ model
 */
interface IModelHub {
    
    /**
     * Danh sách model đã tải về
     */
    val downloadedModels: List<DownloadedModel>
    
    /**
     * Lấy danh sách model mặc định được đề xuất
     */
    fun getDefaultModels(): List<ModelConfig>
    
    /**
     * Tìm kiếm model từ Hugging Face
     * @param query Từ khóa tìm kiếm
     * @param type Loại model cần tìm
     */
    suspend fun searchModels(query: String, type: ModelType? = null): List<ModelConfig>
    
    /**
     * Tải model về thiết bị
     * @param config Cấu hình model cần tải
     * @return Flow tiến trình tải (0-100)
     */
    fun downloadModel(config: ModelConfig): Flow<DownloadProgress>
    
    /**
     * Tạm dừng tải
     */
    fun pauseDownload(modelId: String)
    
    /**
     * Tiếp tục tải
     */
    fun resumeDownload(modelId: String)
    
    /**
     * Hủy tải
     */
    fun cancelDownload(modelId: String)
    
    /**
     * Xóa model đã tải
     */
    suspend fun deleteModel(modelId: String): Result<Unit>
    
    /**
     * Kiểm tra model đã tồn tại chưa
     */
    fun isModelDownloaded(modelId: String): Boolean
    
    /**
     * Lấy đường dẫn local của model
     */
    fun getModelLocalPath(modelId: String): String?
    
    /**
     * Import model từ file bên ngoài (SAF)
     */
    suspend fun importModel(uri: android.net.Uri, config: ModelConfig): Result<DownloadedModel>
    
    /**
     * Quét thư mục model để phát hiện model mới
     */
    suspend fun scanModelsDirectory(): List<DownloadedModel>
    
    /**
     * Lấy thông tin model đã tải
     */
    fun getDownloadedModel(modelId: String): DownloadedModel?
    
    /**
     * Cập nhật thời gian sử dụng cuối
     */
    suspend fun updateLastUsed(modelId: String)
    
    /**
     * Giải phóng bộ nhớ bằng cách xóa các model ít dùng
     * @param targetFreeBytes Mục tiêu dung lượng cần giải phóng
     */
    suspend fun freeUpSpace(targetFreeBytes: Long): Result<Long>
}

/**
 * Tiến trình tải
 */
data class DownloadProgress(
    val modelId: String,
    val progress: Float,          // 0.0 - 1.0
    val downloadedBytes: Long,
    val totalBytes: Long,
    val speedBytesPerSecond: Long,
    val etaSeconds: Long,
    val isComplete: Boolean,
    val error: Throwable? = null
) {
    val progressPercent: Int
        get() = (progress * 100).toInt()
    
    val speedFormatted: String
        get() = formatSpeed(speedBytesPerSecond)
    
    private fun formatSpeed(bytesPerSec: Long): String {
        return when {
            bytesPerSec >= 1024 * 1024 -> String.format("%.2f MB/s", bytesPerSec / (1024.0 * 1024))
            bytesPerSec >= 1024 -> String.format("%.2f KB/s", bytesPerSec / 1024.0)
            else -> "$bytesPerSec B/s"
        }
    }
}
