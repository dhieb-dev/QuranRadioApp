package com.quranradio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quranradio.app.ui.MainViewModel
import com.quranradio.app.ui.QuranRadioApp
import com.quranradio.app.ui.theme.QuranRadioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuranRadioTheme {
                val vm: MainViewModel = viewModel()
                QuranRadioApp(viewModel = vm)
            }
        }
    }
}
