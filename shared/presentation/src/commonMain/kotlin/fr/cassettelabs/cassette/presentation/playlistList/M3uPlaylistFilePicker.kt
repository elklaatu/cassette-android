package fr.cassettelabs.cassette.presentation.playlistList

import androidx.compose.runtime.Composable

/**
 * Returns a launcher that opens a platform file picker for `.m3u` / `.m3u8` playlists.
 * Android uses the Storage Access Framework; other targets report [onUnsupported].
 */
@Composable
internal expect fun rememberM3uPlaylistFilePicker(
    onFilePicked: (fileName: String, content: String) -> Unit,
    onInvalidFile: () -> Unit,
    onReadError: () -> Unit,
    onUnsupported: () -> Unit,
): () -> Unit
