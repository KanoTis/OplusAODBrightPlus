package io.github.kanotis.aodbrightplus.data

import android.content.ContentResolver
import android.content.ContentValues

object AodConfigStore {

    fun read(resolver: ContentResolver): AodUiConfig {
        return runCatching {
            resolver.query(AodConfigProvider.CONTENT_URI, null, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    AodUiConfig(
                        runningMultiplier = c.getString(0)?.toFloatOrNull() ?: 1.2f,
                        wallpaperBrightness = c.getString(1)?.toFloatOrNull() ?: 0.2f,
                    )
                } else AodUiConfig()
            } ?: AodUiConfig()
        }.getOrDefault(AodUiConfig())
    }

    fun write(resolver: ContentResolver, cfg: AodUiConfig) {
        val values = ContentValues().apply {
            put(AodConfigProvider.KEY_RUNNING_BRIGHTNESS_MULTIPLIER, cfg.runningMultiplier)
            put(AodConfigProvider.KEY_WALLPAPER_BRIGHTNESS, cfg.wallpaperBrightness)
        }
        resolver.update(AodConfigProvider.CONTENT_URI, values, null, null)
    }
}
