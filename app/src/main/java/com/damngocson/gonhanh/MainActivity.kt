package com.damngocson.gonhanh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.damngocson.gonhanh.ui.GoNhanhTheme
import com.damngocson.gonhanh.ui.HistoryScreen
import com.damngocson.gonhanh.ui.HomeScreen
import com.damngocson.gonhanh.ui.ResultScreen
import com.damngocson.gonhanh.ui.TypingScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoNhanhTheme {
                val vm: GameViewModel = viewModel()
                BackHandler(enabled = vm.screen != Screen.HOME) { vm.exit() }
                Scaffold { padding ->
                    val modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
                    when (vm.screen) {
                        Screen.HOME -> HomeScreen(vm, modifier)
                        Screen.TYPING -> TypingScreen(vm, modifier)
                        Screen.RESULT -> ResultScreen(vm, modifier)
                        Screen.HISTORY -> HistoryScreen(vm, modifier)
                    }
                }
            }
        }
    }
}
