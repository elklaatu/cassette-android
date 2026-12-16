package fr.cassettelabs.cassette.presentation.playlistList

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberM3uPlaylistFilePicker(
    onFilePicked: (fileName: String, content: String) -> Unit,
    onInvalidFile: () -> Unit,
    onReadError: () -> Unit,
    onUnsupported: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val currentOnFilePicked by rememberUpdatedState(onFilePicked)
    val currentOnInvalidFile by rememberUpdatedState(onInvalidFile)
    val currentOnReadError by rememberUpdatedState(onReadError)

    val launcher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            readM3uPlaylist(context, uri, currentOnFilePicked, currentOnInvalidFile, currentOnReadError)
        }

    return remember(launcher) {
        {
            // MIME types for M3U are unreliable across file managers; allow any and validate extension.
            launcher.launch(arrayOf("*/*"))
        }
    }
}

private fun readM3uPlaylist(
    context: Context,
    uri: Uri,
    onFilePicked: (fileName: String, content: String) -> Unit,
    onInvalidFile: () -> Unit,
    onReadError: () -> Unit,
) {
    try {
        val fileName = queryDisplayName(context, uri) ?: "playlist.m3u"
        if (!isM3uFileName(fileName)) {
            onInvalidFile()
            return
        }
        val content =
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader(Charsets.UTF_8).readText()
            }
        if (content == null) {
            onReadError()
            return
        }
        onFilePicked(fileName, content)
    } catch (_: Exception) {
        onReadError()
    }
}

private fun queryDisplayName(
    context: Context,
    uri: Uri,
): String? {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) {
                return cursor.getString(index)
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}

private fun isM3uFileName(fileName: String): Boolean {
    val lower = fileName.lowercase()
    return lower.endsWith(".m3u") || lower.endsWith(".m3u8")
}
