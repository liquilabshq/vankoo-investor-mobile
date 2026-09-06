package com.liquilabs.vankoo.investor

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

/**
 * El asa de Android sobre la navegación de la app.
 *
 * Misma idea que startKoinAndroid: androidApp arranca y alimenta la app sin importar
 * Navigation ni conocer un NavHostController — lo único que ve es esta clase.
 *
 * Existe por los enlaces profundos. El primero, el que abre la app, lo resuelve el
 * propio NavHost al componerse; los que llegan con la app ya abierta entran por
 * onNewIntent, donde no hay ninguna composición mirando.
 */
class VankooAppHost {

    private var navController: NavHostController? = null

    @Composable
    fun Content() {
        val controller = rememberNavController()
        navController = controller
        App(navController = controller)
    }

    /** Entrega un enlace que llegó con la app ya abierta. */
    fun onNewIntent(intent: Intent) {
        navController?.handleDeepLink(intent)
    }
}
