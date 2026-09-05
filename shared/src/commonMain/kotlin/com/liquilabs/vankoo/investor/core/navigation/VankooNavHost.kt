package com.liquilabs.vankoo.investor.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme

@Composable
fun VankooNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> { TemporaryHome() }
    }
}

/**
 * Stand-in for the investor home, which needs a backend that does not exist
 * yet. It is here so the graph has somewhere to land; sign-in replaces the
 * start destination in the next step.
 */
@Composable
private fun TemporaryHome() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "vankoo",
            style = VankooTheme.typography.display,
            color = VankooTheme.colors.textPrimary,
        )
    }
}
