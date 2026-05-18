package io.github.kanotis.aodbrightplus.data

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Binder
import android.os.Process

class AodConfigProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "io.github.kanotis.aodbrightplus.config"
        private const val PATH_CONFIG = "multiplier_config"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_CONFIG")

        private const val PREFS_NAME = "oplus_aod_bright_plus"
        const val KEY_RUNNING_BRIGHTNESS_MULTIPLIER = "running_brightness_multiplier"
        const val KEY_WALLPAPER_BRIGHTNESS = "wallpaper_brightness"

        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_CONFIG, 1)
        }
    }

    override fun onCreate(): Boolean = true

    private fun prefs() = context?.getSharedPreferences(PREFS_NAME, 0)

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (matcher.match(uri)) {
            1 -> {
                val p = prefs() ?: return null
                val cursor = MatrixCursor(arrayOf(
                    KEY_RUNNING_BRIGHTNESS_MULTIPLIER,
                    KEY_WALLPAPER_BRIGHTNESS,
                ))
                cursor.addRow(arrayOf(
                    p.getFloat(KEY_RUNNING_BRIGHTNESS_MULTIPLIER, 1.2f).toString(),
                    p.getFloat(KEY_WALLPAPER_BRIGHTNESS, 0.2f).toString(),
                ))
                cursor
            }
            else -> null
        }
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        if (Binder.getCallingUid() != Process.myUid()) return 0
        return when (matcher.match(uri)) {
            1 -> {
                val p = prefs() ?: return 0
                val e = p.edit()
                values?.let {
                    if (it.containsKey(KEY_RUNNING_BRIGHTNESS_MULTIPLIER)) {
                        e.putFloat(
                            KEY_RUNNING_BRIGHTNESS_MULTIPLIER,
                            it.getAsFloat(KEY_RUNNING_BRIGHTNESS_MULTIPLIER) ?: 1.2f
                        )
                    }
                    if (it.containsKey(KEY_WALLPAPER_BRIGHTNESS)) {
                        e.putFloat(
                            KEY_WALLPAPER_BRIGHTNESS,
                            it.getAsFloat(KEY_WALLPAPER_BRIGHTNESS) ?: 0.2f
                        )
                    }
                }
                e.apply()
                context?.contentResolver?.notifyChange(uri, null)
                1
            }
            else -> 0
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        1 -> "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_CONFIG"
        else -> null
    }
}
