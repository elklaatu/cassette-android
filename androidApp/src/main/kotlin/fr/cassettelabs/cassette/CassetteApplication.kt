package fr.cassettelabs.cassette

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import fr.cassettelabs.cassette.di.sharedModules
import fr.cassettelabs.cassette.unlock.AppUnlockSession
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class CassetteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CassetteApplication)
            modules(sharedModules())
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStop(owner: LifecycleOwner) {
                    // Require biometric / device PIN again after leaving the app.
                    AppUnlockSession.lock()
                }
            },
        )
    }
}
