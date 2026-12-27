@file:OptIn(ExperimentalComposeUiApi::class)

package com.damngocson.gonhanh.ui

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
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
import com.damngocson.gonhanh.GameViewModel
import com.damngocson.gonhanh.Scoring
import kotlin.math.roundToInt

@Composable
fun TypingScreen(vm: GameViewModel, modifier: Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        // Màn hình thấp (xoay ngang khi bàn phím mở): ẩn bớt để còn chỗ cho đoạn văn.
        val compact = maxHeight < 320.dp
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!compact) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Stat("Thời gian", vm.timeText)
                    Stat("WPM", "${vm.wpm.roundToInt()}")
                    Stat("Chính xác", "${vm.accuracy.roundToInt()}%")
                    Stat("Lỗi", "${vm.errors}")
                }
                LinearProgressIndicator(progress = { vm.progress }, modifier = Modifier.fillMaxWidth())
            }
            PassageView(vm, Modifier.weight(1f).fillMaxWidth())
            InputBox(vm)
            if (!compact) Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                OutlinedButton(onClick = vm::restart) { Text("Làm lại") }
                OutlinedButton(onClick = vm::changePassage) { Text("Đổi đoạn") }
                TextButton(onClick = vm::exit) { Text("Thoát") }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PassageView(vm: GameViewModel, modifier: Modifier) {
    val good = correctColor()
    val bad = wrongColor()
    val highlight = MaterialTheme.colorScheme.primaryContainer
    var currentStart = 0
    val text = buildAnnotatedString {
        vm.words.forEachIndexed { i, word ->
            val done = vm.typed.getOrNull(i)
            val style = when {
                done != null && Scoring.matches(word, done) -> SpanStyle(color = good)
                done != null -> SpanStyle(color = bad, textDecoration = TextDecoration.Underline)
                i == vm.typed.size -> SpanStyle(background = highlight)
                else -> SpanStyle()
            }
            if (i == vm.typed.size) currentStart = length
            withStyle(style) { append(word) }
            append(" ")
        }
    }
    val scroll = rememberScrollState()
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var height by remember { mutableIntStateOf(0) }
    LaunchedEffect(currentStart, layout, height, vm.runId) {
        val l = layout ?: return@LaunchedEffect
        val line = l.getLineForOffset(currentStart.coerceAtMost(l.layoutInput.text.length))
        val top = l.getLineTop(line)
        val lineHeight = l.getLineBottom(line) - top
        // Giữ lại một dòng phía trên nếu đủ chỗ.
        val target = if (height > lineHeight * 2) top - lineHeight else top
        scroll.animateScrollTo(target.toInt().coerceAtLeast(0))
    }
    Box(modifier.onSizeChanged { height = it.height }.verticalScroll(scroll)) {
        Text(text, fontSize = 24.sp, lineHeight = 36.sp, onTextLayout = { layout = it })
    }
}

/** Ẩn menu sao chép/dán. */
private object NoToolbar : TextToolbar {
    override val status = TextToolbarStatus.Hidden
    override fun hide() {}
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
    ) {}
}

@Composable
private fun InputBox(vm: GameViewModel) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(vm.runId) { focus.requestFocus() }
    CompositionLocalProvider(LocalTextToolbar provides NoToolbar) {
        // Yêu cầu bàn phím tắt gợi ý và không chiếm toàn màn hình khi xoay ngang.
        InterceptPlatformTextInput(
            interceptor = { request, next ->
                next.startInputMethod(PlatformTextInputMethodRequest { info: EditorInfo ->
                    request.createInputConnection(info).also {
                        info.inputType = info.inputType or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                        info.imeOptions = info.imeOptions or EditorInfo.IME_FLAG_NO_EXTRACT_UI
                    }
                })
            },
        ) {
            OutlinedTextField(
                value = vm.input,
                onValueChange = vm::onInput,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                singleLine = true,
                placeholder = { Text("Gõ từ được tô nền, rồi nhấn dấu cách") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { vm.commit() }),
            )
        }
    }
}
