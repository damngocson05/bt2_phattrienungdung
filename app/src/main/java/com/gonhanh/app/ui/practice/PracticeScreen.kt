package com.gonhanh.app.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gonhanh.app.data.model.PracticeMode
import com.gonhanh.app.data.model.WordStatus
import com.gonhanh.app.data.repository.TypingRepository
import com.gonhanh.app.ui.theme.CurrentWordBgDark
import com.gonhanh.app.ui.theme.CurrentWordBgLight
import com.gonhanh.app.ui.theme.WordCorrectDark
import com.gonhanh.app.ui.theme.WordCorrectLight
import com.gonhanh.app.ui.theme.WordWrongDark
import com.gonhanh.app.ui.theme.WordWrongLight
import java.util.Locale

private object EmptyTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden
    override fun hide() = Unit
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit
}

@Composable
fun PracticeScreen(
    repository: TypingRepository,
    onFinished: () -> Unit,
    onExit: () -> Unit,
    viewModel: PracticeViewModel = viewModel(factory = PracticeViewModel.Factory(repository))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var viewportHeightPx by remember { mutableIntStateOf(0) }

    val isDark = isSystemInDarkTheme()
    val correctColor = if (isDark) WordCorrectDark else WordCorrectLight
    val wrongColor = if (isDark) WordWrongDark else WordWrongLight
    val currentBgColor = if (isDark) CurrentWordBgDark else CurrentWordBgLight
    val pendingColor = MaterialTheme.colorScheme.onSurface

    LaunchedEffect(Unit) {
        viewModel.navigateToResult.collect {
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Tạo AnnotatedString và ghi nhận vị trí ký tự bắt đầu của từ đang gõ để tự cuộn
    val (annotatedPassage, currentWordStartOffset) = remember(
        uiState.words,
        uiState.currentWordIndex,
        isDark
    ) {
        var currentStart = 0
        val annotated = buildAnnotatedString {
            uiState.words.forEachIndexed { index, wordState ->
                if (index == uiState.currentWordIndex) {
                    currentStart = length
                }
                val style = when {
                    index == uiState.currentWordIndex -> SpanStyle(
                        background = currentBgColor,
                        color = pendingColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    wordState.status == WordStatus.CORRECT -> SpanStyle(
                        color = correctColor
                    )
                    wordState.status == WordStatus.WRONG -> SpanStyle(
                        color = wrongColor,
                        textDecoration = TextDecoration.Underline
                    )
                    else -> SpanStyle(
                        color = pendingColor.copy(alpha = 0.85f)
                    )
                }
                withStyle(style) {
                    append(wordState.text)
                }
                if (index < uiState.words.lastIndex) {
                    append(" ")
                }
            }
        }
        annotated to currentStart
    }

    // Tự động cuộn để luôn thấy từ đang gõ khi nhảy từ hoặc khi bàn phím đóng/mở
    LaunchedEffect(uiState.currentWordIndex, viewportHeightPx, textLayoutResult) {
        val layout = textLayoutResult ?: return@LaunchedEffect
        if (viewportHeightPx <= 0 || annotatedPassage.isEmpty()) return@LaunchedEffect
        val safeOffset = currentWordStartOffset.coerceIn(0, (annotatedPassage.length - 1).coerceAtLeast(0))
        val line = layout.getLineForOffset(safeOffset)
        val lineTop = layout.getLineTop(line)
        val lineBottom = layout.getLineBottom(line)
        val targetScroll = ((lineTop + lineBottom) / 2f - viewportHeightPx * 0.35f)
            .toInt()
            .coerceIn(0, scrollState.maxValue)
        scrollState.animateScrollTo(targetScroll)
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hàng nút điều khiển nhỏ gọn trên cùng để không bị bàn phím che
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallActionButton(
                    text = "Làm lại",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        viewModel.retrySamePassage()
                        focusRequester.requestFocus()
                    },
                    modifier = Modifier.weight(1f)
                )
                SmallActionButton(
                    text = "Đổi đoạn",
                    icon = Icons.Default.SwapHoriz,
                    onClick = {
                        viewModel.changePassage()
                        focusRequester.requestFocus()
                    },
                    modifier = Modifier.weight(1f)
                )
                SmallActionButton(
                    text = "Thoát",
                    icon = Icons.Default.Close,
                    onClick = onExit,
                    modifier = Modifier.weight(1f)
                )
            }

            // Bảng thông số trực tiếp
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val timerText = if (uiState.config.mode == PracticeMode.TIMED_60S) {
                        val sec = ((uiState.remainingMillis + 999L) / 1000L).coerceAtMost(60L)
                        "${sec}s"
                    } else {
                        val totalSec = uiState.elapsedMillis / 1000L
                        String.format(Locale.US, "%02d:%02d", totalSec / 60, totalSec % 60)
                    }

                    LiveStatItem(label = "Đồng hồ", value = timerText)
                    LiveStatItem(
                        label = "WPM",
                        value = String.format(Locale.US, "%.0f", uiState.wpm)
                    )
                    LiveStatItem(
                        label = "Chính xác",
                        value = String.format(Locale.US, "%.0f%%", uiState.accuracy)
                    )
                    LiveStatItem(
                        label = "Số lỗi",
                        value = uiState.errorChars.toString()
                    )
                }
            }

            // Thanh tiến độ
            LinearProgressIndicator(
                progress = { uiState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
            )

            // Đoạn văn mẫu tự cuộn, chữ to rõ
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { viewportHeightPx = it.height }
                        .verticalScroll(scrollState)
                        .padding(16.dp)
                ) {
                    Text(
                        text = annotatedPassage,
                        fontSize = 22.sp,
                        lineHeight = 34.sp,
                        onTextLayout = { textLayoutResult = it }
                    )
                }
            }

            // Ô nhập (vô hiệu hóa menu Paste, chặn Ctrl+V, tắt autocorrect, giữ nguyên Telex/VNI)
            CompositionLocalProvider(LocalTextToolbar provides EmptyTextToolbar) {
                OutlinedTextField(
                    value = uiState.inputValue,
                    onValueChange = viewModel::onInputChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            val isPasteKey = event.key == Key.Paste ||
                                (event.isCtrlPressed && event.key == Key.V)
                            isPasteKey && event.type == KeyEventType.KeyDown
                        },
                    placeholder = {
                        Text(
                            text = if (uiState.hasStarted) {
                                "Gõ tiếp từ đang tô nền..."
                            } else {
                                "Bắt đầu gõ để chạy đồng hồ..."
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.titleLarge,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.None
                    )
                )
            }
        }
    }
}

@Composable
private fun LiveStatItem(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SmallActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}
