package village.xuhh.`fun`.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class ImagePicker actual constructor(
    private val onImageSelected: (ByteArray, String) -> Unit
) {
    actual fun launch() {
        // iOS implementation requires UIImagePickerController integration
        // TODO: Implement with UIKit interop
    }
}

@Composable
actual fun rememberImagePicker(onImageSelected: (ByteArray, String) -> Unit): ImagePicker {
    return remember { ImagePicker(onImageSelected) }
}
