package fr.cassettelabs.cassette.data.remote.subsonic

import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.local.embeddeds.ServerConfigurationWithCustomHeaders
import fr.cassettelabs.cassette.data.local.entities.ServerConfigurationCustomHeaderEntity
import fr.cassettelabs.cassette.data.local.entities.ServerConfigurationEntity

/**
 * In-memory [ServerConfigurationDao] for offline Subsonic remote tests.
 */
internal class FakeServerConfigurationDao(
    serverUrl: String = SubsonicFixtures.BASE_URL,
    username: String = "fixture-user",
    encryptedPassword: String = "fixture-password",
) : ServerConfigurationDao {
    private var configuration: ServerConfigurationWithCustomHeaders? =
        ServerConfigurationWithCustomHeaders(
            serverConfiguration =
                ServerConfigurationEntity(
                    id = 1L,
                    serverUrl = serverUrl,
                    username = username,
                    encryptedPassword = encryptedPassword,
                ),
            customHeaders = emptyList(),
        )

    override suspend fun insertServerConfiguration(serverConfiguration: ServerConfigurationEntity): Long {
        configuration =
            ServerConfigurationWithCustomHeaders(
                serverConfiguration = serverConfiguration.copy(id = 1L),
                customHeaders = configuration?.customHeaders.orEmpty(),
            )
        return 1L
    }

    override suspend fun insertCustomHeaders(customHeaders: List<ServerConfigurationCustomHeaderEntity>) {
        val current = configuration ?: return
        configuration = current.copy(customHeaders = customHeaders)
    }

    override suspend fun deleteCustomHeaders() {
        val current = configuration ?: return
        configuration = current.copy(customHeaders = emptyList())
    }

    override suspend fun deleteServerConfigurations() {
        configuration = null
    }

    override suspend fun getFirstServerConfiguration(): ServerConfigurationWithCustomHeaders? = configuration

    override suspend fun countServerConfigurations(): Int = if (configuration == null) 0 else 1
}
