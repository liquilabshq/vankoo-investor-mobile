package com.liquilabs.vankoo.investor.notification.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.liquilabs.vankoo.investor.notification.domain.repository.SignedInInvestor
import io.github.aakira.napier.Napier
import org.koin.compose.koinInject

/**
 * Asks for permission to notify once the investor has signed in.
 *
 * Android 13 and later show nothing without it, push included. Asking at sign-in and
 * not at launch is deliberate: before the account exists there is nothing to be
 * notified about, and the system only lets the question be asked twice. Android
 * stops showing the dialog by itself after a second "no".
 */
@Composable
fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val signedInInvestor = koinInject<SignedInInvestor>()
    val investorId by signedInInvestor.id().collectAsState(initial = null)
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        Napier.i("Notification permission ${if (granted) "granted" else "denied"}", tag = "push")
    }

    LaunchedEffect(investorId) {
        val alreadyGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (investorId != null && !alreadyGranted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
