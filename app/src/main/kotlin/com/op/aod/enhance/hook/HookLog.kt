package com.op.aod.enhance.hook

import android.util.Log
import com.op.aod.enhance.BuildConfig
import de.robv.android.xposed.XposedBridge

internal object HookLog {

    private const val ENABLE_HOOK_LOGS = false
    private const val TAG = "AOD_Enhance"

    val isEnabled: Boolean
        get() = ENABLE_HOOK_LOGS && BuildConfig.DEBUG

    inline fun d(message: () -> String) {
        if (isEnabled) {
            Log.d(TAG, message())
        }
    }

    inline fun xposed(message: () -> String) {
        if (isEnabled) {
            XposedBridge.log("[$TAG] ${message()}")
        }
    }
}
