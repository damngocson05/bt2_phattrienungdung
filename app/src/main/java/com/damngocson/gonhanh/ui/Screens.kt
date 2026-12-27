package com.damngocson.gonhanh.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.damngocson.gonhanh.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private fun percent(value: Double) = "%.1f%%".format(value)

@Composable
fun HomeScreen(vm: GameViewModel, modifier: Modifier) {
    val saved by vm.saved.collectAsState()
    val s = vm.settings
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("GoNhanh", style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Luyện gõ nhanh, gõ đúng")
        Choice("Ngôn ngữ", Language.entries, s.language, { it.label }) { vm.settings = s.copy(language = it) }
        Choice("Độ khó", Difficulty.entries, s.difficulty, { it.label }) { vm.settings = s.copy(difficulty = it) }
        Choice("Chế độ", Mode.entries, s.mode, { it.label }) { vm.settings = s.copy(mode = it) }
        val record = saved.records[s.recordKey]
        Text(
            if (record == null) "Chưa có kỷ lục cho lựa chọn này" else "Kỷ lục: ${record.roundToInt()} WPM",
            style = MaterialTheme.typography.titleLarge,
        )
        Button(onClick = vm::start, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Bắt đầu") }
        OutlinedButton(onClick = { vm.screen = Screen.HISTORY }, modifier = Modifier.fillMaxWidth()) {
            Text("Lịch sử")
        }
    }
}

@Composable
private fun <T> Choice(title: String, options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach {
                FilterChip(selected = it == selected, onClick = { onSelect(it) }, label = { Text(label(it)) })
            }
        }
    }
}

@Composable
fun ResultScreen(vm: GameViewModel, modifier: Modifier) {
    val r = vm.result ?: return
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Kết quả", style = MaterialTheme.typography.headlineMedium)
            Text("${r.wpm.roundToInt()} WPM", style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            if (vm.newRecord) Text("Bạn vừa phá kỷ lục!", color = correctColor(),
                style = MaterialTheme.typography.titleLarge)
        }
        item {
            Info("Ký tự/phút", "${r.cpm.roundToInt()}")
            Info("Độ chính xác", percent(r.accuracy))
            Info("Tỉ lệ lỗi", percent(r.errorRate))
            Info("Thời gian", "%.1f giây".format(r.seconds))
        }
        item {
            Text("Từ gõ sai (${r.wrong.size})", style = MaterialTheme.typography.titleLarge)
            if (r.wrong.isEmpty()) Text("Không có từ nào sai.")
        }
        items(r.wrong) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Từ đúng: ${it.expected}", color = correctColor())
                    Text("Đã gõ: ${it.typed}", color = wrongColor())
                }
            }
        }
        item {
            Button(onClick = { vm.restart(); vm.screen = Screen.TYPING }, modifier = Modifier.fillMaxWidth()) {
                Text("Gõ lại")
            }
            OutlinedButton(onClick = vm::exit, modifier = Modifier.fillMaxWidth()) { Text("Về trang chủ") }
        }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HistoryScreen(vm: GameViewModel, modifier: Modifier) {
    val saved by vm.saved.collectAsState()
    var confirm by rememberSaveable { mutableStateOf(false) }
    val dates = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN")) }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Lịch sử", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = vm::exit) { Text("Trang chủ") }
            }
        }
        if (saved.history.isEmpty()) {
            item { Text("Chưa có lượt gõ nào. Về trang chủ và nhấn Bắt đầu.") }
        } else {
            item { WpmChart(saved.history.reversed().map { it.wpm.toFloat() }) }
            items(saved.history) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${it.wpm.roundToInt()} WPM, chính xác ${percent(it.accuracy)}", fontWeight = FontWeight.Bold)
                        val s = it.settings
                        Text("${s.language.label}, ${s.difficulty.label}, ${s.mode.label}")
                        Text(dates.format(Date(it.time)), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                OutlinedButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Xóa lịch sử")
                }
            }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Xóa lịch sử?") },
        text = { Text("Toàn bộ lượt gõ đã lưu sẽ bị xóa. Kỷ lục vẫn được giữ.") },
        confirmButton = { TextButton(onClick = { vm.clearHistory(); confirm = false }) { Text("Xóa") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Hủy") } },
    )
}

@Composable
private fun WpmChart(values: List<Float>) {
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val max = maxOf(values.maxOrNull() ?: 0f, 10f)
    Column {
        Text("WPM (cao nhất trên trục: ${max.roundToInt()}), cũ đến mới")
        Canvas(Modifier.fillMaxWidth().height(180.dp).padding(8.dp)) {
            for (i in 0..4) {
                val y = size.height * i / 4
                drawLine(grid, Offset(0f, y), Offset(size.width, y))
            }
            val points = values.mapIndexed { i, v ->
                val x = if (values.size == 1) size.width / 2 else size.width * i / (values.size - 1)
                Offset(x, size.height * (1 - v / max))
            }
            points.zipWithNext().forEach { (a, b) -> drawLine(line, a, b, strokeWidth = 3.dp.toPx()) }
            points.forEach { drawCircle(line, 4.dp.toPx(), it) }
        }
    }
}
