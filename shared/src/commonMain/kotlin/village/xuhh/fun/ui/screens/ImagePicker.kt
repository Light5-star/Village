package village.xuhh.`fun`.ui.screens

import androidx.compose.runtime.Composable

expect class ImagePicker(onImageSelected: (ByteArray, String) -> Unit) {
    fun launch()
}

@Composable
expect fun rememberImagePicker(onImageSelected: (ByteArray, String) -> Unit): ImagePicker
