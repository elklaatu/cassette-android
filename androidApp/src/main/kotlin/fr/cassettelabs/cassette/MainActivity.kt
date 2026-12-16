package fr.cassettelabs.cassette

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import fr.cassettelabs.cassette.domain.usecases.configuration.HasServerConfigurationUseCase
import fr.cassettelabs.cassette.unlock.AppLockScreen
import fr.cassettelabs.cassette.unlock.AppUnlockSession
import fr.cassettelabs.cassette.unlock.DeviceCredentialAvailability
import fr.cassettelabs.cassette.unlock.deviceCredentialAvailability
import fr.cassettelabs.cassette.unlock.promptDeviceCredentialUnlock
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {
    private var keepSplash = true
    private val hasServerConfigurationUseCase: HasServerConfigurationUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { keepSplash }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()

        lifecycleScope.launch {
            val hasValidServerConfiguration = hasServerConfigurationUseCase()
            maybeBypassUnlockWhenUnavailable(hasValidServerConfiguration)

            setContent {
                val isUnlocked by AppUnlockSession.isUnlocked.collectAsState()
                var unlockError by remember { mutableStateOf<String?>(null) }
                var autoPrompt by remember { mutableStateOf(true) }

                when {
                    !hasValidServerConfiguration || isUnlocked -> {
                        App(hasValidServerConfiguration = hasValidServerConfiguration)
                    }
                    else -> {
                        AppLockScreen(
                            errorMessage = unlockError,
                            autoPrompt = autoPrompt,
                            onUnlockClicked = {
                                autoPrompt = false
                                promptDeviceCredentialUnlock(
                                    activity = this@MainActivity,
                                    onSuccess = {
                                        unlockError = null
                                        AppUnlockSession.unlock()
                                    },
                                    onError = { message ->
                                        unlockError = message
                                    },
                                    onCancel = {
                                        // Stay on lock screen; user can tap Unlock again.
                                    },
                                )
                            },
                        )
                    }
                }
            }

            keepSplash = false
        }
    }

    private fun maybeBypassUnlockWhenUnavailable(hasValidServerConfiguration: Boolean) {
        if (!hasValidServerConfiguration) return
        when (deviceCredentialAvailability(this)) {
            DeviceCredentialAvailability.Available -> Unit
            DeviceCredentialAvailability.NotEnrolled,
            DeviceCredentialAvailability.Unavailable,
            -> AppUnlockSession.unlock()
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return

        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_PERMISSION_REQUEST_CODE)
    }

    private companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
}
