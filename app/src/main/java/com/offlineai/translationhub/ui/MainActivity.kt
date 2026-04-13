package com.offlineai.translationhub.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.offlineai.translationhub.core.hardware.HardwareProfiler
import com.offlineai.translationhub.core.model.DefaultModelsProvider
import com.offlineai.translationhub.core.model.ModelType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(this@MainActivity)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(context: android.content.Context) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Trang chủ", "Phần cứng", "Models", "Kiến trúc")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline AI Translation Hub") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.Home
                                    1 -> Icons.Default.Memory
                                    2 -> Icons.Default.Download
                                    else -> Icons.Default.Info
                                },
                                contentDescription = title
                            )
                        },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeTab()
                1 -> HardwareTab(context)
                2 -> ModelsTab()
                3 -> ArchitectureTab()
            }
        }
    }
}

@Composable
fun HomeTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Offline AI Translation Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ứng dụng dịch thuật AI chạy hoàn toàn offline trên thiết bị Android",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Text("Tính năng chính", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        val features = listOf(
            "🎤 Dịch hội thoại trực tiếp" to "Giọng nói → Văn bản → Dịch → Giọng nói",
            "📝 Tóm tắt hội thoại" to "Ghi âm → STT → LLM tóm tắt ý chính",
            "📷 OCR & Dịch bảng biểu" to "Camera → OCR → Dịch → Overlay lên ảnh",
            "📦 Model Hub" to "Tải model từ Hugging Face, import từ SAF",
            "🔒 100% Offline" to "Không cần internet sau khi tải model"
        )

        items(features) { (title, desc) ->
            FeatureCard(title = title, description = desc)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun FeatureCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun HardwareTab(context: android.content.Context) {
    val profiler = HardwareProfiler.getInstance(context)
    val hardwareInfo = remember {
        mapOf(
            "Tổng RAM" to profiler.formatBytes(profiler.getTotalRam()),
            "RAM khả dụng" to profiler.formatBytes(profiler.getAvailableRam()),
            "RAM đang dùng" to "${String.format("%.1f", profiler.getRamUsagePercent())}%",
            "Low Memory" to if (profiler.isLowMemory()) "⚠️ Có" else "✅ Không",
            "Storage trống" to profiler.formatBytes(profiler.getAvailableStorage()),
            "CPU Architecture" to profiler.getCpuArchitecture(),
            "NEON Support" to if (profiler.isNeonSupported()) "✅ Có" else "❌ Không",
            "Arm64-v8a" to if (profiler.isArm64Supported()) "✅ Có" else "❌ Không",
            "Tổng Storage" to profiler.formatBytes(profiler.getTotalStorage())
        )
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Thông tin phần cứng", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        hardwareInfo.forEach { (key, value) ->
            HardwareInfoRow(key = key, value = value)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (profiler.getTotalRam() >= 6L * 1024 * 1024 * 1024)
                    Color(0xFFC8E6C9) else Color(0xFFFFF9C4)
            )
        ) {
            Text(
                modifier = Modifier.padding(16.dp),
                text = if (profiler.getTotalRam() >= 6L * 1024 * 1024 * 1024)
                    "✅ Thiết bị đạt yêu cầu tối thiểu (6GB RAM)"
                else
                    "⚠️ RAM thiết bị dưới 6GB - Một số model lớn có thể không chạy được",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun HardwareInfoRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = key, fontWeight = FontWeight.Medium)
        Text(text = value)
    }
}

@Composable
fun ModelsTab() {
    val models = DefaultModelsProvider.getAllDefaultModels()

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Model hỗ trợ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(models) { model ->
            ModelCard(model)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ModelCard(model: com.offlineai.translationhub.core.model.ModelConfig) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = model.name,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                ModelTypeBadge(type = model.type)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = model.description, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("📦 ${model.sizeFormatted}", style = MaterialTheme.typography.bodySmall)
                Text("💾 RAM: ${model.minRamFormatted}", style = MaterialTheme.typography.bodySmall)
                Text("📝 ${model.format.name}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ModelTypeBadge(type: ModelType) {
    val (text, color) = when (type) {
        ModelType.STT -> "STT" to Color(0xFF2196F3)
        ModelType.TRANSLATION -> "Dịch" to Color(0xFF4CAF50)
        ModelType.LLM -> "LLM" to Color(0xFFFF9800)
        ModelType.OCR -> "OCR" to Color(0xFF9C27B0)
    }
    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun ArchitectureTab() {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Kiến trúc hệ thống", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            ArchitectureSection(
                title = "Strategy Pattern",
                items = listOf(
                    "ISpeechRecognizer - Giao diện STT",
                    "ITranslator - Giao diện dịch thuật",
                    "ISummarizer - Giao diện tóm tắt",
                    "IOCREngine - Giao diện OCR"
                )
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            ArchitectureSection(
                title = "AI Engine Manager",
                items = listOf(
                    "Load-on-Demand: Chỉ nạp model khi dùng",
                    "Active Unload: Giải phóng engine cũ trước khi nạp mới",
                    "Single Active: Chỉ 1 engine mỗi loại active",
                    "Hardware-Aware: Check RAM trước khi load"
                )
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            ArchitectureSection(
                title = "Hardware Profiler",
                items = listOf(
                    "Kiểm tra RAM tổng và khả dụng",
                    "Kiểm tra storage trống",
                    "Phát hiện CPU architecture (arm64-v8a)",
                    "Quy tắc chặn: Model >500MB && RAM <800MB → BLOCK"
                )
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            ArchitectureSection(
                title = "Tech Stack",
                items = listOf(
                    "UI: Jetpack Compose, Material 3",
                    "AI Engine: whisper.cpp, llama.cpp (JNI/C++)",
                    "Translation: ONNX Runtime Mobile",
                    "OCR: Google ML Kit Vision",
                    "Architecture: MVVM, Strategy Pattern"
                )
            )
        }
    }
}

@Composable
fun ArchitectureSection(title: String, items: List<String>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(text = "• ", fontWeight = FontWeight.Bold)
                    Text(text = item)
                }
            }
        }
    }
}
