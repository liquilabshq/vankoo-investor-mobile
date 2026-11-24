package com.liquilabs.vankoo.investor.core.platform

import androidx.compose.runtime.Composable

/**
 * A photo from the device, as JPEG or PNG bytes.
 *
 * Core's own type, so the picker knows nothing of who asked for the photo: the profile
 * context wraps it into its own when it uploads the DNI.
 */
class PickedPhoto(val bytes: ByteArray, val contentType: String)

/**
 * Opens the system's own photo pickers. Nothing here asks for a permission: both the
 * Android photo picker and iOS's PHPicker run outside the app, and the camera on each
 * is the system's camera screen, which asks for itself.
 */
interface ImagePicker {
    /** False on a device without a camera, such as the iOS simulator. */
    val canTakePhoto: Boolean
    fun pickFromGallery()
    fun takePhoto()
}

/**
 * Remembers a picker bound to the current screen. [onPicked] runs on the main thread,
 * and never when the person backs out without choosing.
 */
@Composable
expect fun rememberImagePicker(onPicked: (PickedPhoto) -> Unit): ImagePicker
