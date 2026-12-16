package fr.cassettelabs.cassette.domain.di

import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.GetTrackLyricsUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.GetAlbumTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.GetAlbumUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.RefreshAlbumTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.RefreshAlbumUseCase
import fr.cassettelabs.cassette.domain.usecases.albumList.GetAllAlbumsUseCase
import fr.cassettelabs.cassette.domain.usecases.artistDetail.GetArtistAlbumsUseCase
import fr.cassettelabs.cassette.domain.usecases.artistDetail.GetArtistUseCase
import fr.cassettelabs.cassette.domain.usecases.artistDetail.RefreshArtistUseCase
import fr.cassettelabs.cassette.domain.usecases.artistList.GetAllArtistsUseCase
import fr.cassettelabs.cassette.domain.usecases.artistList.RefreshArtistsUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistCreate.CreatePlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistCreate.ImportM3uPlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.DeletePlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistCreate.GetAllTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.GetAllPlaylistsUseCase
import fr.cassettelabs.cassette.domain.usecases.search.SearchLibraryUseCase
import fr.cassettelabs.cassette.domain.usecases.trackList.ObserveAllTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.trackList.RefreshTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.GetCurrentTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.GetPlaybackStateUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.GetPlaybackQueueUseCase
import fr.cassettelabs.cassette.domain.usecases.GetPlaylistCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistDetail.AddTracksToPlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistDetail.GetPlaylistTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.GetPlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.GetRecentlyAddedAlbumsUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.ClearLibraryCacheUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.GetServerConfigurationUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.HasServerConfigurationUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.LogoutUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PausePlaybackUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.PingServerUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayCurrentTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.ReorderPlaybackQueueUseCase
import fr.cassettelabs.cassette.domain.usecases.albumList.RefreshAlbumsUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.RefreshPlaylistsUseCase
import fr.cassettelabs.cassette.domain.usecases.configuration.SaveServerConfigurationUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SeekPlaybackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SetPlaybackRepeatModeUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SetPlaybackShuffleEnabledUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SkipToNextTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SkipToPreviousTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.EnqueueUpcomingTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayDjSessionUseCase
import fr.cassettelabs.cassette.domain.usecases.download.DownloadTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.SaveDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.StartDjSessionUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.StopDjSessionUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSessionStateUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.TestDjLlmConnectionUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.TestDjLastFmConnectionUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.ConnectLastFmUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.DisconnectLastFmUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmConfigurationUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmStatsUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmWrappedUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.SetAlbumStarredUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.GetStarredLibraryUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.SetTrackStarredUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule =
    module {
        // Server Configuration
        singleOf(::PingServerUseCase)
        singleOf(::GetServerConfigurationUseCase)
        singleOf(::SaveServerConfigurationUseCase)
        singleOf(::HasServerConfigurationUseCase)
        singleOf(::LogoutUseCase)
        singleOf(::ClearLibraryCacheUseCase)

        // Albums
        singleOf(::GetAlbumUseCase)
        singleOf(::GetAlbumTracksUseCase)
        singleOf(::RefreshAlbumUseCase)
        singleOf(::RefreshAlbumTracksUseCase)
        singleOf(::GetAlbumCoverArtUseCase)
        singleOf(::GetTrackLyricsUseCase)
        singleOf(::GetRecentlyAddedAlbumsUseCase)
        singleOf(::GetAllAlbumsUseCase)
        singleOf(::RefreshAlbumsUseCase)
        singleOf(::GetStarredLibraryUseCase)
        singleOf(::SetTrackStarredUseCase)
        singleOf(::SetAlbumStarredUseCase)
        singleOf(::GetArtistUseCase)
        singleOf(::GetArtistAlbumsUseCase)
        singleOf(::RefreshArtistUseCase)
        singleOf(::GetAllArtistsUseCase)
        singleOf(::RefreshArtistsUseCase)

        // Playlists
        singleOf(::CreatePlaylistUseCase)
        singleOf(::ImportM3uPlaylistUseCase)
        singleOf(::DeletePlaylistUseCase)
        singleOf(::GetAllTracksUseCase)
        singleOf(::ObserveAllTracksUseCase)
        singleOf(::RefreshTracksUseCase)
        singleOf(::GetAllPlaylistsUseCase)
        singleOf(::GetPlaylistUseCase)
        singleOf(::GetPlaylistTracksUseCase)
        singleOf(::AddTracksToPlaylistUseCase)
        singleOf(::GetPlaylistCoverArtUseCase)
        singleOf(::RefreshPlaylistsUseCase)

        // Search
        singleOf(::SearchLibraryUseCase)

        // Playback
        singleOf(::GetCurrentTrackUseCase)
        singleOf(::GetPlaybackQueueUseCase)
        singleOf(::GetPlaybackStateUseCase)
        singleOf(::PausePlaybackUseCase)
        singleOf(::PlayCurrentTrackUseCase)
        singleOf(::PlayTrackUseCase)
        singleOf(::ReorderPlaybackQueueUseCase)
        singleOf(::SeekPlaybackUseCase)
        singleOf(::SetPlaybackRepeatModeUseCase)
        singleOf(::SetPlaybackShuffleEnabledUseCase)
        singleOf(::SkipToNextTrackUseCase)
        singleOf(::SkipToPreviousTrackUseCase)
        singleOf(::EnqueueUpcomingTracksUseCase)
        singleOf(::PlayDjSessionUseCase)
        singleOf(::DownloadTrackUseCase)

        // LLM DJ
        singleOf(::GetDjSettingsUseCase)
        singleOf(::SaveDjSettingsUseCase)
        singleOf(::StartDjSessionUseCase)
        singleOf(::StopDjSessionUseCase)
        singleOf(::GetDjSessionStateUseCase)
        singleOf(::TestDjLlmConnectionUseCase)
        singleOf(::TestDjLastFmConnectionUseCase)

        // Last.fm stats
        singleOf(::GetLastFmConfigurationUseCase)
        singleOf(::ConnectLastFmUseCase)
        singleOf(::DisconnectLastFmUseCase)
        singleOf(::GetLastFmStatsUseCase)
        singleOf(::GetLastFmWrappedUseCase)
    }
