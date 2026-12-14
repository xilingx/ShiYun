package com.poetry.nia

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poetry.nia.core.designsystem.theme.PoetryTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.ui.PoetryApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by viewModel.readingPreferences.collectAsStateWithLifecycle()
            val isDark = prefs.paperTheme == PaperTheme.INK_NIGHT

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { isDark },
                )
                onDispose {}
            }

            PoetryTheme(
                paperTheme = prefs.paperTheme,
                accentTheme = prefs.accentTheme,
                fontStyle = prefs.fontStyle,
            ) {
                PoetryApp()
            }
        }
    }
}
