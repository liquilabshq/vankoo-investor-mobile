package com.liquilabs.vankoo.investor.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.liquilabs.vankoo.investor.home.presentation.HomeScreen
import com.liquilabs.vankoo.investor.iam.presentation.navigation.SignInRoute
import com.liquilabs.vankoo.investor.iam.presentation.navigation.iamGraph

@Composable
fun VankooNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SignInRoute,
        modifier = modifier,
    ) {
        iamGraph(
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
                    navController.navigate(SignInRoute) {
                        popUpTo<HomeRoute> { inclusive = true }
                    }
                },
            )
        }
    }
}
