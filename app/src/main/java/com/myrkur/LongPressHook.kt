package com.myrkur

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

object LongPressHook {
    private const val TAG = "TrustedDisplay/LongPress"

    // long press shortcuts requires a long chain of patching permissions to get working and I cant be asked.
    // this disables long press shortcuts in the display UI app launcher
    fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        try {
            val dragLayer = XposedHelpers.findClass("com.android.launcher3.secondarydisplay.SecondaryDragLayer", lpparam.classLoader)

            val methods = dragLayer.declaredMethods.filter {
                it.name == "onIconLongClicked"
            }

            XposedBridge.log("$TAG: Found ${methods.size} matching methods")

            for (method in methods) {
                XposedBridge.log("$TAG: Hooking ${method.name}(" + method.parameterTypes.joinToString { it.name } + ")")

                XposedBridge.hookMethod(method, object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            XposedBridge.log("$TAG: Blocking secondary launcher long press")
                            param.result = true
                        }
                    }
                )
            }

        } catch (t: Throwable) {
            // Log.e(TAG, "Long Press hook error", t)
            XposedBridge.log(t)
        }
    }
}