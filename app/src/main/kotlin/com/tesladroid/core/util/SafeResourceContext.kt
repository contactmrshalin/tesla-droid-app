package com.tesladroid.core.util

import android.app.Application
import android.app.Service
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.util.Log

@Suppress("DEPRECATION")
class SafeResources(private val base: Resources) : Resources(base.assets, base.displayMetrics, base.configuration) {

    override fun getString(id: Int): String {
        return try {
            base.getString(id)
        } catch (_: NotFoundException) {
            getFallbackString(id)
        }
    }

    override fun getString(id: Int, vararg formatArgs: Any?): String {
        return try {
            base.getString(id, *formatArgs)
        } catch (_: NotFoundException) {
            val fallback = getFallbackString(id)
            try {
                String.format(fallback, *formatArgs)
            } catch (_: Throwable) {
                fallback
            }
        }
    }

    override fun getText(id: Int): CharSequence {
        return try {
            base.getText(id)
        } catch (_: NotFoundException) {
            getFallbackString(id)
        }
    }

    override fun getText(id: Int, def: CharSequence?): CharSequence? {
        return try {
            base.getText(id, def)
        } catch (_: NotFoundException) {
            getFallbackString(id)
        }
    }

    companion object {
        fun getFallbackString(resId: Int): String {
            val mapVal = ATTD_STRING_MAP[resId]
            if (mapVal != null) {
                return mapVal
            }
            return "System notification ($resId)"
        }

        fun installGlobally(app: Application) {
            try {
                val safeRes = if (app.resources is SafeResources) app.resources as SafeResources else SafeResources(app.resources)

                // 1. Hook Application's mBase (ContextImpl.mResources)
                try {
                    val mBaseField = ContextWrapper::class.java.getDeclaredField("mBase").apply { isAccessible = true }
                    val baseContext = mBaseField.get(app)
                    if (baseContext != null) {
                        val resField = baseContext.javaClass.getDeclaredField("mResources").apply { isAccessible = true }
                        resField.set(baseContext, safeRes)
                    }
                } catch (t: Throwable) {
                    Log.w("SafeResources", "Hook mBase failed: ${t.message}")
                }

                // 2. Hook Application.mLoadedApk.mResources
                try {
                    val mLoadedApkField = Application::class.java.getDeclaredField("mLoadedApk").apply { isAccessible = true }
                    val loadedApk = mLoadedApkField.get(app)
                    if (loadedApk != null) {
                        val mResField = loadedApk.javaClass.getDeclaredField("mResources").apply { isAccessible = true }
                        mResField.set(loadedApk, safeRes)
                    }
                } catch (t: Throwable) {
                    Log.w("SafeResources", "Hook mLoadedApk failed: ${t.message}")
                }

                // 3. Hook ActivityThread mPackages & mResourcePackages
                try {
                    val atClass = Class.forName("android.app.ActivityThread")
                    val currentAtMethod = atClass.getMethod("currentActivityThread")
                    val at = currentAtMethod.invoke(null)
                    if (at != null) {
                        for (fieldName in listOf("mPackages", "mResourcePackages")) {
                            try {
                                val field = atClass.getDeclaredField(fieldName).apply { isAccessible = true }
                                val map = field.get(at) as? Map<*, *> ?: continue
                                for (entry in map.values) {
                                    val apk = (entry as? java.lang.ref.WeakReference<*>)?.get() ?: continue
                                    val resField = apk.javaClass.getDeclaredField("mResources").apply { isAccessible = true }
                                    resField.set(apk, safeRes)
                                }
                            } catch (_: Throwable) {}
                        }
                    }
                } catch (t: Throwable) {
                    Log.w("SafeResources", "Hook ActivityThread failed: ${t.message}")
                }
                Log.i("SafeResources", "installGlobally completed successfully")
            } catch (e: Throwable) {
                Log.e("SafeResources", "installGlobally error: ${e.message}", e)
            }
        }

        fun hookRunningServices() {
            try {
                val atClass = Class.forName("android.app.ActivityThread")
                val currentAt = atClass.getMethod("currentActivityThread").invoke(null) ?: return
                val mServicesField = atClass.getDeclaredField("mServices").apply { isAccessible = true }
                val mServices = mServicesField.get(currentAt) as? Map<*, *> ?: return
                for (service in mServices.values) {
                    if (service is Service) {
                        val baseField = ContextWrapper::class.java.getDeclaredField("mBase").apply { isAccessible = true }
                        val sBase = baseField.get(service) as? Context ?: continue
                        val resField = sBase.javaClass.getDeclaredField("mResources").apply { isAccessible = true }
                        val curRes = resField.get(sBase) as? Resources
                        if (curRes != null && curRes !is SafeResources) {
                            resField.set(sBase, SafeResources(curRes))
                            Log.i("SafeResources", "Hooked resources for service: ${service.javaClass.name}")
                        }
                    }
                }
            } catch (_: Throwable) {}
        }
    }
}

class SafeResourceContext(base: Context) : ContextWrapper(base) {
    private val safeResources by lazy {
        if (base.resources is SafeResources) base.resources else SafeResources(base.resources)
    }

    override fun getResources(): Resources = safeResources
}
