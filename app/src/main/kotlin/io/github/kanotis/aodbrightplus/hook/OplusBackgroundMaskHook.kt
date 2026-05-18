package io.github.kanotis.aodbrightplus.hook

import android.view.View
import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker

internal object OplusBackgroundMaskHook {

    private val resourceNameCache = HashMap<Int, Boolean>()

    fun YukiBaseHooker.hookOplusBackgroundMask() {
        View::class.java.resolve()
            .firstMethod {
                name = "setAlpha"
                parameters(Float::class)
            }.hook {
                before {
                    val view = instance as? View ?: return@before
                    if (!view.isTargetMaskCached()) return@before

                    val originalAlpha = args(0).any() as? Float ?: return@before
                    val strength = 1f - AodConfigReader.read().wallpaperBrightness
                    val adjustedAlpha = (originalAlpha * strength).coerceIn(0f, 1f)
                    args(0).set(adjustedAlpha)
                }
            }
    }

    private fun View.isTargetMaskCached(): Boolean {
        val className = javaClass.name
        if (className.isGradientMask()) return true
        if (className != "android.view.View") return false

        val viewId = id
        if (viewId == View.NO_ID) return false
        synchronized(resourceNameCache) {
            resourceNameCache[viewId]?.let { return it }
        }
        val isTarget = runCatching {
            resources.getResourceEntryName(viewId).isBackgroundMask()
        }.getOrDefault(false)
        synchronized(resourceNameCache) {
            resourceNameCache[viewId] = isTarget
        }
        return isTarget
    }

    private fun String.isGradientMask(): Boolean =
        contains("GradientBlurImageView", ignoreCase = true) ||
            contains("GradientColorImageView", ignoreCase = true)

    private fun String.isBackgroundMask(): Boolean =
        equals("oplus_background_mask", ignoreCase = true) ||
            equals("blur_mask_view", ignoreCase = true) ||
            equals("color_mask_view", ignoreCase = true)
}
