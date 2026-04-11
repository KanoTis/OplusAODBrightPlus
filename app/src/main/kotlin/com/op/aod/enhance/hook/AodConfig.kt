package com.op.aod.enhance.hook

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper

internal data class AodConfig(
    val initDark: Int = 80,
    val initBright: Int = 160,
    val runningMultiplier: Float = 1.6f,
    val enablePanoramic: Boolean = true,
    val enableSettingsSupport: Boolean = true,
    val blockSingleClick: Boolean = true,
)

internal object AodConfigReader {
    private val uri: Uri = Uri.parse("content://com.op.aod.enhance.config/aod_config")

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
                        initDark = c.getString(0)?.toIntOrNull() ?: 80,
                        initBright = c.getString(1)?.toIntOrNull() ?: 160,
                        runningMultiplier = c.getString(2)?.toFloatOrNull() ?: 1.6f,
                        enablePanoramic = c.getString(3)?.toBooleanStrictOrNull() ?: true,
                        enableSettingsSupport = c.getString(4)?.toBooleanStrictOrNull() ?: true,
                        blockSingleClick = c.getString(5)?.toBooleanStrictOrNull() ?: true,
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
