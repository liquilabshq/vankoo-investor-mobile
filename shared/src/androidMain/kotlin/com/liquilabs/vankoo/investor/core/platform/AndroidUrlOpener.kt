package com.liquilabs.vankoo.investor.core.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Opens the URL with whatever handles `https` on the device.
 *
 * Started from the application context, hence NEW_TASK: the browser gets its own
 * task and our activity stays where it was, so the `vankoo://` redirect Stripe sends
 * afterwards lands back on the same instance through onNewIntent.
 */
class AndroidUrlOpener(private val context: Context) : UrlOpener {
    override fun open(url: String): Boolean = try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
