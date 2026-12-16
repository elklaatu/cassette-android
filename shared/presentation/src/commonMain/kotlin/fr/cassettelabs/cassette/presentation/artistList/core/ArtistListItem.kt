package fr.cassettelabs.cassette.presentation.artistList.core

import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.artist_list_album_count_format
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.presentation.core.CoverArtLoading
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import org.jetbrains.compose.resources.pluralStringResource

@Composable
internal fun ArtistListItem(
    modifier: Modifier = Modifier,
    artist: Artist,
    coverArtStatus: CoverArtLoadingStatus? = artist.coverArtFilePath?.let { CoverArtLoadingStatus.Loaded(it) },
    onClick: () -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .clickable(onClick = onClick)
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.76f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            val loadedCoverArtPath =
                (coverArtStatus as? CoverArtLoadingStatus.Loaded)?.filePath ?: artist.coverArtFilePath
            if (loadedCoverArtPath != null) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = loadedCoverArtPath,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            } else if (coverArtStatus == CoverArtLoadingStatus.Loading) {
                CoverArtLoading()
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.48f),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = artist.name,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (artist.albumCount > 0) {
                Text(
                    text =
                        pluralStringResource(
                            Res.plurals.artist_list_album_count_format,
                            artist.albumCount,
                            artist.albumCount,
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun ArtistListItemPreview() {
    CassetteTheme {
        ArtistListItem(
            artist =
                Artist(
                    id = "1",
                    name = "Daft Punk",
                    albumCount = 4,
                ),
            onClick = {},
        )
    }
}
