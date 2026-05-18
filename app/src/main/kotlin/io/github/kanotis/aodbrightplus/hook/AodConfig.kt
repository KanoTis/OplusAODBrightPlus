package io.github.kanotis.aodbrightplus.hook

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread

internal data class AodConfig(
    val runningMultiplier: Float = 1.2f,
    val wallpaperBrightness: Float = 0.2f,
)

internal object AodConfigReader {
    private val uri: Uri = Uri.parse("content://io.github.kanotis.aodbrightplus.config/multiplier_config")

    @Volatile
    private var cached: AodConfig = AodConfig()

    @Volatile
    private var cacheLoaded: Boolean = false

    @Volatile
    private var observerRegistered: Boolean = false

    @Volatile
    private var appContext: Context? = null

    private var observerThread: HandlerThread? = null

    fun startObserve(context: Context?) {
        bindContext(context)
    }

    fun read(context: Context?): AodConfig {
        bindContext(context)
        if (cacheLoaded) return cached
        val resolvedContext = appContext ?: currentAppContext?.also(::bindContext) ?: return cached
        val fresh = readFromProvider(resolvedContext)
        cached = fresh
        cacheLoaded = true
        return fresh
    }

    fun read(): AodConfig {
        if (cacheLoaded) return cached
        return read(appContext ?: currentAppContext)
    }

    fun currentContext(): Context? = currentAppContext

    private fun bindContext(context: Context?) {
        val resolvedContext = context?.applicationContext ?: context ?: return
        appContext = resolvedContext
        ensureObserver(resolvedContext)
    }

    private fun ensureObserver(context: Context) {
        if (observerRegistered) return
        synchronized(this) {
            if (observerRegistered) return
            val resolvedContext = context.applicationContext ?: context
            appContext = resolvedContext
            if (!cacheLoaded) {
                cached = readFromProvider(resolvedContext)
                cacheLoaded = true
            }
            val observerHandler = observerThread?.let { Handler(it.looper) } ?: HandlerThread("AOD_ConfigObserver").apply {
                start()
                observerThread = this
            }.let { Handler(it.looper) }
            val contentObserver = object : ContentObserver(observerHandler) {
                override fun onChange(selfChange: Boolean) {
                    onChange(selfChange, null)
                }

                override fun onChange(selfChange: Boolean, changedUri: Uri?) {
                    cached = readFromProvider(appContext ?: resolvedContext)
                    cacheLoaded = true
                }
            }
            val registered = runCatching {
                resolvedContext.contentResolver.registerContentObserver(uri, false, contentObserver)
            }.isSuccess
            if (registered) {
                observerRegistered = true
            }
        }
    }

    private fun readFromProvider(context: Context): AodConfig {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    AodConfig(
                        runningMultiplier = c.getString(0)?.toFloatOrNull() ?: 1.2f,
                        wallpaperBrightness = c.getString(1)?.toFloatOrNull() ?: 0.2f,
                    )
                } else AodConfig()
            } ?: AodConfig()
        }.getOrDefault(AodConfig())
    }

    private val currentAppContext: Context?
        get() = runCatching {
            val activityThreadClass = Class.forName("android.app.ActivityThread")
            activityThreadClass.getMethod("currentApplication").invoke(null) as? Context
        }.getOrNull() ?: runCatching {
            val appGlobalsClass = Class.forName("android.app.AppGlobals")
            appGlobalsClass.getMethod("getInitialApplication").invoke(null) as? Context
        }.getOrNull()
}
