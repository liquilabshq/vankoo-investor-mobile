package com.liquilabs.vankoo.investor.core.platform

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

/**
 * The Android photo picker for the gallery and the system camera for a new photo.
 *
 * The camera goes through `TakePicturePreview`, which hands back a bitmap and needs no
 * FileProvider. The price is resolution: it is the preview size, enough to read a DNI
 * and much smaller to upload, which is fine while nobody reads it automatically.
 */
@Composable
actual fun rememberImagePicker(onPicked: (PickedPhoto) -> Unit): ImagePicker {
    val context = LocalContext.current
    val callback = rememberUpdatedState(onPicked)

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { context.readPhoto(it) }?.let(callback.value)
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { PickedPhoto(it.toJpeg(), JPEG) }?.let(callback.value)
    }

    return remember(context) {
        object : ImagePicker {
            override val canTakePhoto: Boolean =
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

            override fun pickFromGallery() =
                gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

            override fun takePhoto() = camera.launch(null)
        }
    }
}

/** JPEG and PNG travel as they are; anything else (HEIC, WebP) is re-encoded as JPEG. */
private fun Context.readPhoto(uri: Uri): PickedPhoto? {
    val type = contentResolver.getType(uri)
    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    if (type == JPEG || type == PNG) return PickedPhoto(bytes, type)
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    return PickedPhoto(bitmap.toJpeg(), JPEG)
}

private fun Bitmap.toJpeg(): ByteArray =
    ByteArrayOutputStream().use { out ->
        compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        out.toByteArray()
    }

private const val JPEG = "image/jpeg"
private const val PNG = "image/png"
private const val JPEG_QUALITY = 85
