package io.github.kanotis.aodbrightplus

import com.highcapable.yukihookapi.annotation.xposed.InjectYukiHookWithXposed
import com.highcapable.yukihookapi.hook.xposed.proxy.IYukiHookXposedInit
import com.highcapable.yukihookapi.hook.factory.encase
import com.highcapable.yukihookapi.YukiHookAPI
import io.github.kanotis.aodbrightplus.hook.MainHook

@InjectYukiHookWithXposed(
    sourcePath = "src/main",
    modulePackageName = "io.github.kanotis.aodbrightplus",
    entryClassName = "HookEntryXposed"
)
object HookEntry : IYukiHookXposedInit {

    override fun onInit() {
        YukiHookAPI.configs {
            debugLog {
                tag = "OplusAODBrightPlus"
                isEnable = false
                isRecord = false
                elements(TAG, PRIORITY)
            }
            isDebug = false
        }
    }

    override fun onHook() = encase(MainHook)

}
