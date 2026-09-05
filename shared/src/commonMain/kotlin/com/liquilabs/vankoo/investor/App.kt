package com.liquilabs.vankoo.investor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme

/**
 * Application shell, entered from both platforms.
 *
 * All it does today is establish the theme, which follows the device setting
 * rather than an in-app switch. The navigation graph lands here next.
 */
@Composable
fun App() {
    VankooTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VankooTheme.colors.surfaceBase),
        )
    }
}
