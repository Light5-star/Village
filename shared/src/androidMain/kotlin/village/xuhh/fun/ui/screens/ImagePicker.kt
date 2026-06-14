package village.xuhh.`fun`.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual class ImagePicker actual constructor(
    private val onImageSelected: (ByteArray, String) -> Unit
) {
    private var launcher: (() -> Unit)? = null

    fun setLauncher(launchFn: () -> Unit) {
        launcher = launchFn
    }

    actual fun launch() {
        launcher?.invoke()
    }
}

@Composable
actual fun rememberImagePicker(onImageSelected: (ByteArray, String) -> Unit): ImagePicker {
    val context = LocalContext.current
    val picker = remember { ImagePicker(onImageSelected) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.use { stream ->
                stream.readBytes()
            } ?: return@let

            val fileName = queryFileName(context, it)
            onImageSelected(bytes, fileName)
        }
    }

    picker.setLauncher { launcher.launch("image/*") }
    return picker
}

private fun queryFileName(context: Context, uri: Uri): String {
    var name = "image.jpg"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex >= 0) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}
