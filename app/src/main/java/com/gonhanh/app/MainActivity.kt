package com.gonhanh.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gonhanh.app.ui.navigation.GoNhanhNavGraph
import com.gonhanh.app.ui.theme.GoNhanhTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as GoNhanhApplication).typingRepository
        setContent {
            GoNhanhTheme {
                GoNhanhNavGraph(repository = repository)
            }
        }
    }
}
