package com.offlineai.translationhub.core.ai

import android.graphics.Bitmap
import android.graphics.Rect

/**
 * Interface cho module OCR (Nhận dạng ký tự quang học)
 * Strategy Pattern - cho phép thay thế các engine khác nhau (ML Kit, Tesseract, v.v.)
 */
interface IOCREngine {
    
    /**
     * Trạng thái của engine
     */
    val isInitialized: Boolean
    val isProcessing: Boolean
    
    /**
     * Khởi tạo engine
     * @param languages Danh sách ngôn ngữ cần nhận diện (vi, en, zh, ja, ko, v.v.)
     */
    suspend fun initialize(languages: List<String> = listOf("en", "vi")): Result<Unit>
    
    /**
     * Nhận dạng văn bản từ bitmap
     * @param image Ảnh cần nhận dạng
     * @param region Vùng ảnh cần nhận diện (null = toàn bộ ảnh)
     * @return Kết quả nhận dạng
     */
    suspend fun recognizeText(
        image: Bitmap,
        region: Rect? = null
    ): Result<OCRResult>
    
    /**
     * Nhận dạng văn bản và giữ nguyên bố cục (cho overlay)
     * @param image Ảnh cần nhận dạng
     * @return Kết quả với thông tin vị trí từng khối văn bản
     */
    suspend fun recognizeTextWithLayout(image: Bitmap): Result<OCRResultWithLayout>
    
    /**
     * Nhận dạng bảng biểu (table)
     * @param image Ảnh bảng biểu
     * @return Cấu trúc bảng đã nhận dạng
     */
    suspend fun recognizeTable(image: Bitmap): Result<TableStructure>
    
    /**
     * Giải phóng tài nguyên
     */
    fun release()
    
    /**
     * Kiểm tra engine sẵn sàng
     */
    fun isReady(): Boolean
}

/**
 * Kết quả OCR cơ bản
 */
data class OCRResult(
    val text: String,
    val confidence: Float,
    val blocks: List<TextBlock> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Khối văn bản với vị trí
 */
data class TextBlock(
    val text: String,
    val boundingBox: Rect,
    val confidence: Float,
    val lines: List<TextLine> = emptyList()
)

/**
 * Dòng văn bản với vị trí
 */
data class TextLine(
    val text: String,
    val boundingBox: Rect,
    val confidence: Float,
    val words: List<TextWord> = emptyList()
)

/**
 * Từ với vị trí
 */
data class TextWord(
    val text: String,
    val boundingBox: Rect,
    val confidence: Float
)

/**
 * Kết quả OCR với thông tin bố cục (cho overlay)
 */
data class OCRResultWithLayout(
    val originalImage: Bitmap,
    val textBlocks: List<TextBlock>,
    val translatedOverlay: Bitmap? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Cấu trúc bảng
 */
data class TableStructure(
    val rows: List<TableRow>,
    val columnCount: Int,
    val rowCount: Int,
    val confidence: Float
)

data class TableRow(
    val cells: List<TableCell>
)

data class TableCell(
    val text: String,
    val rowIndex: Int,
    val columnIndex: Int,
    val boundingBox: Rect? = null
)

/**
 * Factory để tạo IOCREngine
 */
interface IOCREngineFactory {
    fun createMLKitEngine(): IOCREngine
    fun createTesseractEngine(): IOCREngine
}
