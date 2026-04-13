package com.offlineai.translationhub.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.offlineai.translationhub.ui.theme.OfflineAITranslationHubTheme

/**
 * MainActivity - Entry point cho UI
 * 
 * TODO: Triển khai các màn hình:
 * - ConversationScreen (Dịch hội thoại trực tiếp)
 * - SummarizeScreen (Tóm tắt hội thoại)
 * - OCRScreen (Quét & dịch văn bản)
 * - ModelHubScreen (Quản lý model)
 * - SettingsScreen (Cài đặt)
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OfflineAITranslationHubTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    // Placeholder - sẽ được thay thế bằng Navigation và các màn hình thực
    Text(
        text = "Offline AI Translation Hub\n\n" +
                "Bước 1 hoàn tất:\n" +
                "✓ Cấu trúc dự án\n" +
                "✓ Strategy Pattern Interfaces\n" +
                "✓ Hardware Profiler\n" +
                "✓ Model Config & Hub\n" +
                "✓ AI Engine Manager\n" +
                "✓ JNI Stubs",
        modifier = modifier.padding(16.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    OfflineAITranslationHubTheme {
        MainScreen()
    }
}
