package fr.cassettelabs.cassette.data.remote.player

import fr.cassettelabs.cassette.core.helpers.CipherHelper
import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.remote.ktor.currentTimeMillis
import fr.cassettelabs.cassette.data.remote.ktor.md5
import io.ktor.http.URLBuilder
import io.ktor.http.encodedPath

/**
 * Builds Subsonic/OpenSubsonic `stream.view` URLs the same way [fr.cassettelabs.cassette.data.repositories.PlaybackRepositoryImpl]
 * did inline before MediaResolver extraction.
 */
internal class SubsonicStreamUrlBuilder(
    private val serverConfigurationDao: ServerConfigurationDao,
    private val cipherHelper: CipherHelper,
) : StreamUrlBuilder {
    override suspend fun build(trackId: String): ResolvedMedia.Remote {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration
        val salt = currentTimeMillis().toString(16)
        val password = cipherHelper.decrypt(server.encryptedPassword)
        val url =
            URLBuilder(server.serverUrl.trimEnd('/')).apply {
                encodedPath = "${encodedPath.trimEnd('/')}/rest/stream.view"
                parameters.append("id", trackId)
                parameters.append("u", server.username)
                parameters.append("t", md5(password + salt))
                parameters.append("s", salt)
                parameters.append("v", "1.16.1")
                parameters.append("c", "Cassette")
                parameters.append("format", "mp3")
            }.buildString()
        val headers =
            configuration.customHeaders
                .filter { it.name.isNotBlank() }
                .associate { customHeader -> customHeader.name to cipherHelper.decrypt(customHeader.encryptedValue) }
        return ResolvedMedia.Remote(url = url, headers = headers)
    }
}
