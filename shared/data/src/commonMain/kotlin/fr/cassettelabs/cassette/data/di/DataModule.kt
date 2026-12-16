package fr.cassettelabs.cassette.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import fr.cassettelabs.cassette.core.coroutines.CoroutineDispatchers
import fr.cassettelabs.cassette.data.local.CassetteDatabase
import fr.cassettelabs.cassette.data.local.DatabaseBuilderFactory
import fr.cassettelabs.cassette.data.local.dao.AlbumDao
import fr.cassettelabs.cassette.data.local.dao.AlbumTrackDao
import fr.cassettelabs.cassette.data.local.dao.ArtistDao
import fr.cassettelabs.cassette.data.dj.CandidateCatalogBuilder
import fr.cassettelabs.cassette.data.dj.DjSessionEngine
import fr.cassettelabs.cassette.data.local.dao.CoverArtDao
import fr.cassettelabs.cassette.data.local.dao.DjSettingsDao
import fr.cassettelabs.cassette.data.local.dao.DownloadedTrackDao
import fr.cassettelabs.cassette.data.local.dao.LocalDataDao
import fr.cassettelabs.cassette.data.local.dao.PlaybackQueueDao
import fr.cassettelabs.cassette.data.local.dao.PlaylistDao
import fr.cassettelabs.cassette.data.local.dao.PlaylistTrackDao
import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.local.dao.TrackDao
import fr.cassettelabs.cassette.data.remote.datasources.AlbumRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.datasources.PlaylistRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.datasources.SearchRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.datasources.TrackRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.ktor.ExternalHttpClientProvider
import fr.cassettelabs.cassette.data.remote.ktor.KtorClientProviderImpl
import fr.cassettelabs.cassette.data.remote.ktor.plugins.CassetteRequestAuthenticationPluginProvider
import fr.cassettelabs.cassette.data.remote.ktor.plugins.CassetteRequestDefaultsPluginProvider
import fr.cassettelabs.cassette.data.remote.ktor.plugins.LoggerPluginProvider
import fr.cassettelabs.cassette.data.remote.lastfm.LastFmClient
import fr.cassettelabs.cassette.data.remote.llm.LlmClient
import fr.cassettelabs.cassette.data.remote.download.TrackDownloadClient
import fr.cassettelabs.cassette.data.remote.player.DefaultMediaResolver
import fr.cassettelabs.cassette.data.remote.player.DownloadedTrackStore
import fr.cassettelabs.cassette.data.remote.player.MediaResolver
import fr.cassettelabs.cassette.data.remote.player.NoopStreamCacheStore
import fr.cassettelabs.cassette.data.remote.player.StreamCacheStore
import fr.cassettelabs.cassette.data.remote.player.StreamUrlBuilder
import fr.cassettelabs.cassette.data.remote.player.SubsonicStreamUrlBuilder
import fr.cassettelabs.cassette.data.repositories.AlbumRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.DjSettingsRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.DownloadedTracksRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.LastFmRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.LyricsRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.PlaybackRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.PlaylistRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.SearchRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.ServerConfigurationRepositoryImpl
import fr.cassettelabs.cassette.data.repositories.TrackRepositoryImpl
import fr.cassettelabs.cassette.domain.repositories.AlbumRepository
import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository
import fr.cassettelabs.cassette.domain.repositories.DownloadedTracksRepository
import fr.cassettelabs.cassette.domain.repositories.LastFmRepository
import fr.cassettelabs.cassette.domain.repositories.LyricsRepository
import fr.cassettelabs.cassette.domain.repositories.PlaybackRepository
import fr.cassettelabs.cassette.domain.repositories.PlaylistRepository
import fr.cassettelabs.cassette.domain.repositories.SearchRepository
import fr.cassettelabs.cassette.domain.repositories.ServerConfigurationRepository
import fr.cassettelabs.cassette.domain.repositories.TrackRepository
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

private const val EXTERNAL_HTTP_CLIENT = "externalHttpClient"

val dataModule =
    module {
        includes(dataPlatformModule)

        single<CassetteDatabase> {
            get<DatabaseBuilderFactory>()
                .create()
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(get<CoroutineDispatchers>().io)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
        single<LocalDataDao> { get<CassetteDatabase>().localDataDao() }
        single<ServerConfigurationDao> { get<CassetteDatabase>().serverConfigurationDao() }
        single<AlbumDao> { get<CassetteDatabase>().albumDao() }
        single<AlbumTrackDao> { get<CassetteDatabase>().albumTrackDao() }
        single<ArtistDao> { get<CassetteDatabase>().artistDao() }
        single<CoverArtDao> { get<CassetteDatabase>().coverArtDao() }
        single<TrackDao> { get<CassetteDatabase>().trackDao() }
        single<PlaylistDao> { get<CassetteDatabase>().playlistDao() }
        single<PlaylistTrackDao> { get<CassetteDatabase>().playlistTrackDao() }
        single<PlaybackQueueDao> { get<CassetteDatabase>().playbackQueueDao() }
        single<DjSettingsDao> { get<CassetteDatabase>().djSettingsDao() }
        single<DownloadedTrackDao> { get<CassetteDatabase>().downloadedTrackDao() }

        singleOf(::KtorClientProviderImpl)
        single<HttpClient> { get<KtorClientProviderImpl>().getClient() }
        singleOf(::CassetteRequestDefaultsPluginProvider)
        singleOf(::CassetteRequestAuthenticationPluginProvider)
        singleOf(::LoggerPluginProvider)

        singleOf(::ExternalHttpClientProvider)
        single<HttpClient>(named(EXTERNAL_HTTP_CLIENT)) { get<ExternalHttpClientProvider>().getClient() }
        single { LlmClient(httpClient = get(named(EXTERNAL_HTTP_CLIENT))) }
        single { LastFmClient(httpClient = get(named(EXTERNAL_HTTP_CLIENT))) }
        singleOf(::CandidateCatalogBuilder)

        singleOf(::AlbumRemoteDataSourceImpl)
        singleOf(::PlaylistRemoteDataSourceImpl)
        singleOf(::SearchRemoteDataSourceImpl)
        singleOf(::TrackRemoteDataSourceImpl)
        single<TrackDownloadClient> {
            val remote = get<TrackRemoteDataSourceImpl>()
            TrackDownloadClient(remote::downloadTrack)
        }

        singleOf(::NoopStreamCacheStore) bind StreamCacheStore::class
        singleOf(::SubsonicStreamUrlBuilder) bind StreamUrlBuilder::class
        singleOf(::DefaultMediaResolver) bind MediaResolver::class

        singleOf(::DownloadedTracksRepositoryImpl) binds
            arrayOf(DownloadedTracksRepository::class, DownloadedTrackStore::class)

        singleOf(::ServerConfigurationRepositoryImpl) bind ServerConfigurationRepository::class
        singleOf(::AlbumRepositoryImpl) bind AlbumRepository::class
        singleOf(::PlaylistRepositoryImpl) bind PlaylistRepository::class
        singleOf(::PlaybackRepositoryImpl) bind PlaybackRepository::class
        singleOf(::SearchRepositoryImpl) bind SearchRepository::class
        singleOf(::TrackRepositoryImpl) bind TrackRepository::class
        singleOf(::LyricsRepositoryImpl) bind LyricsRepository::class
        singleOf(::DjSettingsRepositoryImpl) bind DjSettingsRepository::class
        singleOf(::LastFmRepositoryImpl) bind LastFmRepository::class
        singleOf(::DjSessionEngine) bind DjSessionRepository::class
    }

expect val dataPlatformModule : Module
