package com.liquilabs.vankoo.investor.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.liquilabs.vankoo.investor.home.presentation.HomeScreen
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.iam.presentation.navigation.SignInRoute
import com.liquilabs.vankoo.investor.iam.presentation.navigation.iamGraph
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

@Composable
fun VankooNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val observeSession: ObserveSession = koinInject()

    // Where the app opens depends on whether a session survived the last launch, and
    // that is a read from disk. It is answered once and never again: making it state
    // the NavHost follows would send someone back to sign-in mid-flow the moment the
    // token was cleared. Null means the answer has not arrived.
    var startDestination by remember { mutableStateOf<Any?>(null) }
    LaunchedEffect(Unit) {
        startDestination = if (observeSession().first() != null) HomeRoute else SignInRoute()
    }

    // One frame of nothing while a local file is read. There is no splash screen in
    // the mockups, and inventing one to cover a few milliseconds would be a screen
    // nobody designed.
    val start = startDestination ?: return

    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier,
    ) {
        iamGraph(
            navController = navController,
            onSignedIn = {
                navController.navigate(HomeRoute) {
                    // Sign-in leaves the stack, so back does not return to a
                    // form the investor has already passed.
                    popUpTo<SignInRoute> { inclusive = true }
                }
            },
        )

        composable<HomeRoute> {
            HomeScreen(
                onSignedOut = {
                    navController.navigate(SignInRoute()) {
                        popUpTo<HomeRoute> { inclusive = true }
                    }
                },
            )
        }
    }
}
