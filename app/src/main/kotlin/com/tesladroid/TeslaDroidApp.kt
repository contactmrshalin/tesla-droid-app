package com.tesladroid

import android.app.Application
import android.content.res.Resources
import com.tesladroid.core.util.SafeResources

class TeslaDroidApp : Application() {

    private var safeResourcesInstance: SafeResources? = null

    companion object {
        lateinit var instance: TeslaDroidApp
            private set
    }

    override fun getResources(): Resources {
        val base = super.getResources()
        if (safeResourcesInstance == null) {
            safeResourcesInstance = SafeResources(base)
        }
        return safeResourcesInstance!!
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        SafeResources.installGlobally(this)
        try {
            com.tesladroid.core.util.AppPreferences(this).syncAllToTeslaMirror()
        } catch (_: Throwable) {}
        try {
            com.tesladroid.core.receiver.WifiAutoStartManager.start(this)
        } catch (t: Throwable) {
            android.util.Log.w("TeslaDroidApp", "Failed to start WifiAutoStartManager: ${t.message}")
        }
    }
}
