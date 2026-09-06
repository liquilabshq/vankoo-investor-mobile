package com.liquilabs.vankoo.investor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.navigation.VankooNavHost

/**
 * Application shell, entered from both platforms.
 *
 * It establishes the theme — which follows the device setting rather than an
 * in-app switch — and hands the screen to the navigation graph.
 */
@Composable
fun App() {
    VankooTheme {
        VankooNavHost(
            modifier = Modifier
                .fillMaxSize()
                .background(VankooTheme.colors.surfaceBase),
        )
    }
}
