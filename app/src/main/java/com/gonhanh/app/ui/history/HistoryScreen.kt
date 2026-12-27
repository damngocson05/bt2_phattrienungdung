package com.gonhanh.app.ui.history

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gonhanh.app.data.model.TypingHistoryEntry
import com.gonhanh.app.data.repository.TypingRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    repository: TypingRepository,
    onBack: () -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(repository))
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    var showConfirmDelete by remember { mutableStateOf(false) }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text(text = "Xóa lịch sử?") },
            text = {
                Text(
                    text = "Toàn bộ 20 lượt luyện tập gần nhất sẽ bị xóa. Kỷ lục WPM của bạn vẫn được giữ nguyên."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearHistory()
                        showConfirmDelete = false
                    }
                ) {
                    Text(text = "Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text(text = "Hủy")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Lịch sử luyện tập") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                },
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = { showConfirmDelete = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Xóa lịch sử"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Chưa có lượt luyện tập nào",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hoàn thành một bài gõ để xem biểu đồ và lịch sử tại đây.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Đảo thứ tự cho biểu đồ: cũ bên trái, mới bên phải
            val chartData = remember(history) { history.reversed() }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    WpmLineChartCard(entries = chartData)
                }

                item {
                    Text(
                        text = "20 lượt gần nhất (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(history, key = { it.id }) { entry ->
                    HistoryItemCard(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun WpmLineChartCard(entries: List<TypingHistoryEntry>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val pointSurfaceColor = MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Biểu đồ WPM",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Cũ → Mới",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val leftPad = 42.dp.toPx()
                val rightPad = 16.dp.toPx()
                val topPad = 18.dp.toPx()
                val bottomPad = 24.dp.toPx()

                val chartWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                val minRaw = entries.minOf { it.wpm }
                val maxRaw = entries.maxOf { it.wpm }

                val yMin: Double
                val yMax: Double
                if (maxRaw - minRaw < 2.0) {
                    yMin = (floor(minRaw) - 5.0).coerceAtLeast(0.0)
                    yMax = ceil(maxRaw) + 5.0
                } else {
                    val pad = (maxRaw - minRaw) * 0.15
                    yMin = (floor(minRaw - pad)).coerceAtLeast(0.0)
                    yMax = ceil(maxRaw + pad)
                }
                val yRange = (yMax - yMin).coerceAtLeast(1.0)

                val textPaint = Paint().apply {
                    isAntiAlias = true
                    color = labelColor.toArgb()
                    textSize = 11.dp.toPx()
                }

                // Vẽ lưới ngang và nhãn trục Y (3 mốc)
                for (step in 0..2) {
                    val ratio = step / 2f
                    val y = topPad + chartHeight * (1f - ratio)
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPad, y),
                        end = Offset(leftPad + chartWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    val valueAtTick = yMin + yRange * ratio
                    drawContext.canvas.nativeCanvas.drawText(
                        String.format(Locale.US, "%.0f", valueAtTick),
                        4.dp.toPx(),
                        y + 4.dp.toPx(),
                        textPaint
                    )
                }

                // Tính tọa độ từng điểm (xử lý đúng kể cả khi chỉ có 1 lượt)
                val points = entries.mapIndexed { index, item ->
                    val x = if (entries.size == 1) {
                        leftPad + chartWidth / 2f
                    } else {
                        leftPad + (index.toFloat() / (entries.size - 1).toFloat()) * chartWidth
                    }
                    val normY = ((item.wpm - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                    val y = topPad + chartHeight * (1f - normY)
                    Offset(x, y)
                }

                if (points.size >= 2) {
                    val fillPath = Path().apply {
                        moveTo(points.first().x, topPad + chartHeight)
                        points.forEach { p -> lineTo(p.x, p.y) }
                        lineTo(points.last().x, topPad + chartHeight)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                lineColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + chartHeight
                        )
                    )

                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                } else if (points.size == 1) {
                    // Khi chỉ có 1 lượt: vẽ đường ngang dẫn hướng qua điểm duy nhất
                    val p = points.first()
                    drawLine(
                        color = lineColor.copy(alpha = 0.35f),
                        start = Offset(leftPad, p.y),
                        end = Offset(leftPad + chartWidth, p.y),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }

                // Vẽ các điểm tròn
                points.forEachIndexed { idx, p ->
                    val isLatest = idx == points.lastIndex
                    drawCircle(
                        color = pointSurfaceColor,
                        radius = if (isLatest) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = p
                    )
                    drawCircle(
                        color = lineColor,
                        radius = if (isLatest) 4.5.dp.toPx() else 3.2.dp.toPx(),
                        center = p
                    )
                }

                // Nhãn WPM tại điểm mới nhất (hoặc điểm duy nhất)
                val latestPoint = points.last()
                val latestValueText = String.format(Locale.US, "%.1f", entries.last().wpm)
                val valuePaint = Paint().apply {
                    isAntiAlias = true
                    color = lineColor.toArgb()
                    textSize = 11.dp.toPx()
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                val labelY = (latestPoint.y - 10.dp.toPx()).coerceAtLeast(12.dp.toPx())
                drawContext.canvas.nativeCanvas.drawText(
                    latestValueText,
                    latestPoint.x,
                    labelY,
                    valuePaint
                )

                // Nhãn trục X: Cũ / Mới (hoặc Lượt 1 nếu có 1 lượt)
                val xTextPaint = Paint().apply {
                    isAntiAlias = true
                    color = labelColor.toArgb()
                    textSize = 11.dp.toPx()
                }
                val bottomTextY = size.height - 4.dp.toPx()
                if (entries.size == 1) {
                    xTextPaint.textAlign = Paint.Align.CENTER
                    drawContext.canvas.nativeCanvas.drawText(
                        "Lượt 1",
                        leftPad + chartWidth / 2f,
                        bottomTextY,
                        xTextPaint
                    )
                } else {
                    xTextPaint.textAlign = Paint.Align.LEFT
                    drawContext.canvas.nativeCanvas.drawText("Cũ nhất", leftPad, bottomTextY, xTextPaint)
                    xTextPaint.textAlign = Paint.Align.RIGHT
                    drawContext.canvas.nativeCanvas.drawText(
                        "Mới nhất",
                        leftPad + chartWidth,
                        bottomTextY,
                        xTextPaint
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(entry: TypingHistoryEntry) {
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val dateText = remember(entry.timestampMillis) {
        formatter.format(Date(entry.timestampMillis))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${entry.language.displayName} • ${entry.difficulty.displayName} • ${entry.mode.displayName}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "Chính xác: %.1f%% • Thời gian: %.1fs",
                        entry.accuracy,
                        entry.durationMillis / 1000.0
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "%.1f", entry.wpm),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "WPM",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
