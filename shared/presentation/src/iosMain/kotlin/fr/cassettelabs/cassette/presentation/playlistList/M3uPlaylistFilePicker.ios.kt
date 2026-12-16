package fr.cassettelabs.cassette.presentation.playlistList

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal actual fun rememberM3uPlaylistFilePicker(
    onFilePicked: (fileName: String, content: String) -> Unit,
    onInvalidFile: () -> Unit,
    onReadError: () -> Unit,
    onUnsupported: () -> Unit,
): () -> Unit {
    val currentOnUnsupported by rememberUpdatedState(onUnsupported)
    return remember {
        { currentOnUnsupported() }
    }
}
