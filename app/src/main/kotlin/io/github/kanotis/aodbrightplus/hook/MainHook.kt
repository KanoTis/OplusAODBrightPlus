package io.github.kanotis.aodbrightplus.hook

import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import io.github.kanotis.aodbrightplus.hook.BrightnessHook.hookAutoBrightnessMultiplier
import io.github.kanotis.aodbrightplus.hook.OplusBackgroundMaskHook.hookOplusBackgroundMask

/**
 * OplusAOD亮度增强 - Hook 主入口
 */
object MainHook : YukiBaseHooker() {

    override fun onHook() {
        loadApp(name = SYSTEM_UI) {
            AodConfigReader.startObserve(AodConfigReader.currentContext())
            hookAutoBrightnessMultiplier()
            hookOplusBackgroundMask()
        }
    }

    private const val SYSTEM_UI = "com.android.systemui"

}
