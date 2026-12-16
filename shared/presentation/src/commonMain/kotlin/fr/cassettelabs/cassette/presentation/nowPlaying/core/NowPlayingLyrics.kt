package fr.cassettelabs.cassette.presentation.nowPlaying.core

import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.now_playing_lyrics_empty
import cassette.shared.presentation.generated.resources.now_playing_lyrics_error
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.cassettelabs.cassette.domain.models.LyricsLoadingStatus
import fr.cassettelabs.cassette.domain.models.StructuredLyrics
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NowPlayingLyrics(
    lyricsStatus: LyricsLoadingStatus?,
    activeLineIndex: Int,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when (lyricsStatus) {
            null, LyricsLoadingStatus.Loading -> {
                CircularProgressIndicator(color = contentColor)
            }
            LyricsLoadingStatus.Empty -> {
                LyricsMessage(
                    text = stringResource(Res.string.now_playing_lyrics_empty),
                    contentColor = contentColor,
                )
            }
            is LyricsLoadingStatus.Error -> {
                LyricsMessage(
                    text = stringResource(Res.string.now_playing_lyrics_error),
                    contentColor = contentColor,
                )
            }
            is LyricsLoadingStatus.Loaded -> {
                val lyrics = lyricsStatus.lyrics.preferred
                if (lyrics == null) {
                    LyricsMessage(
                        text = stringResource(Res.string.now_playing_lyrics_empty),
                        contentColor = contentColor,
                    )
                } else {
                    SyncedLyricsList(
                        lyrics = lyrics,
                        activeLineIndex = activeLineIndex,
                        contentColor = contentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricsMessage(
    text: String,
    contentColor: Color,
) {
    Text(
        modifier = Modifier.padding(horizontal = 24.dp),
        text = text,
        color = contentColor.copy(alpha = 0.72f),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun SyncedLyricsList(
    lyrics: StructuredLyrics,
    activeLineIndex: Int,
    contentColor: Color,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(activeLineIndex) {
        if (activeLineIndex >= 0) {
            listState.animateScrollToItem(activeLineIndex.coerceAtMost(lyrics.lines.lastIndex))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        itemsIndexed(
            items = lyrics.lines,
            key = { index, line -> "$index-${line.startMs}-${line.text}" },
        ) { index, line ->
            val isActive = lyrics.synced && index == activeLineIndex
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = line.text,
                color =
                    when {
                        isActive -> contentColor
                        lyrics.synced && activeLineIndex >= 0 -> contentColor.copy(alpha = 0.42f)
                        else -> contentColor.copy(alpha = 0.86f)
                    },
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                style =
                    if (isActive) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
            )
        }
    }
}
