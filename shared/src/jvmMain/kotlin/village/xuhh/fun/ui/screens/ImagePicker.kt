package village.xuhh.`fun`.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

actual class ImagePicker actual constructor(
    private val onImageSelected: (ByteArray, String) -> Unit
) {
    actual fun launch() {
        val chooser = JFileChooser()
        chooser.fileFilter = FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "bmp", "webp")
        val result = chooser.showOpenDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) {
            val file = chooser.selectedFile
            onImageSelected(file.readBytes(), file.name)
        }
    }
}

@Composable
actual fun rememberImagePicker(onImageSelected: (ByteArray, String) -> Unit): ImagePicker {
    return remember { ImagePicker(onImageSelected) }
}
