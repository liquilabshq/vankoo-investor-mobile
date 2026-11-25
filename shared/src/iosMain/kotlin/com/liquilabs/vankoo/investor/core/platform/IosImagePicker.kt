package com.liquilabs.vankoo.investor.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

/**
 * PHPicker for the library and UIImagePickerController for the camera.
 *
 * Whatever comes back is re-encoded as JPEG: the library hands out HEIC by default,
 * and Profile only signs uploads for JPEG and PNG.
 *
 * Both delegates are held by the remembered object, because UIKit keeps only a weak
 * reference to a delegate and an unreferenced one is collected before it is called.
 */
@Composable
actual fun rememberImagePicker(onPicked: (PickedPhoto) -> Unit): ImagePicker {
    val host = LocalUIViewController.current
    val callback = rememberUpdatedState(onPicked)

    return remember(host) {
        object : ImagePicker {
            private val libraryDelegate = LibraryDelegate { callback.value(it) }
            private val cameraDelegate = CameraDelegate { callback.value(it) }

            override val canTakePhoto: Boolean = UIImagePickerController.isSourceTypeAvailable(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
            )

            override fun pickFromGallery() {
                val configuration = PHPickerConfiguration().apply {
                    filter = PHPickerFilter.imagesFilter
                    selectionLimit = 1
                }
                val picker = PHPickerViewController(configuration)
                picker.delegate = libraryDelegate
                host.presentViewController(picker, animated = true, completion = null)
            }

            override fun takePhoto() {
                if (!canTakePhoto) return
                val picker = UIImagePickerController()
                picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                picker.delegate = cameraDelegate
                host.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

private class LibraryDelegate(
    private val onPicked: (PickedPhoto) -> Unit,
) : NSObject(), PHPickerViewControllerDelegateProtocol {
    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
        result.itemProvider.loadDataRepresentationForTypeIdentifier(IMAGE_TYPE) { data, _ ->
            val photo = data?.let { UIImage.imageWithData(it) }?.toJpegPhoto() ?: return@loadDataRepresentationForTypeIdentifier
            dispatch_async(dispatch_get_main_queue()) { onPicked(photo) }
        }
    }
}

private class CameraDelegate(
    private val onPicked: (PickedPhoto) -> Unit,
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage ?: return
        image.toJpegPhoto()?.let(onPicked)
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
    }
}

private fun UIImage.toJpegPhoto(): PickedPhoto? =
    UIImageJPEGRepresentation(this, JPEG_QUALITY)?.toByteArray()?.let { PickedPhoto(it, "image/jpeg") }

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val bytes = ByteArray(size)
    if (size > 0) bytes.usePinned { memcpy(it.addressOf(0), this.bytes, length) }
    return bytes
}

private const val IMAGE_TYPE = "public.image"
private const val JPEG_QUALITY = 0.85
