package com.myrkur

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

class TrustedDisplay : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {

        if (lpparam.packageName == "com.android.launcher3") {
            LongPressHook.install(lpparam)
            return
        }

        if (lpparam.packageName == "android" || lpparam.packageName == "system") {
            try {
                TrustedDisplayHook.install(lpparam)
            } catch (t: Throwable) {
                XposedBridge.log("System server hook installation error")
                XposedBridge.log(t)
            }
            return
        }
    }
}