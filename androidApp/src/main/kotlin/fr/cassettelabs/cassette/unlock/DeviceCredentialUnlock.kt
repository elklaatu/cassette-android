package fr.cassettelabs.cassette.unlock

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import fr.cassettelabs.cassette.R

internal enum class DeviceCredentialAvailability {
    Available,
    NotEnrolled,
    Unavailable,
}

internal fun deviceCredentialAvailability(activity: FragmentActivity): DeviceCredentialAvailability {
    val manager = BiometricManager.from(activity)
    return when (
        manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        )
    ) {
        BiometricManager.BIOMETRIC_SUCCESS -> DeviceCredentialAvailability.Available
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> DeviceCredentialAvailability.NotEnrolled
        else -> DeviceCredentialAvailability.Unavailable
    }
}

internal fun promptDeviceCredentialUnlock(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onError: (message: String) -> Unit,
    onCancel: () -> Unit = {},
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt =
        BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence,
                ) {
                    if (
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                    ) {
                        onCancel()
                    } else {
                        onError(errString.toString())
                    }
                }
            },
        )

    val promptInfo =
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.app_lock_prompt_title))
            .setSubtitle(activity.getString(R.string.app_lock_prompt_subtitle))
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()

    prompt.authenticate(promptInfo)
}
