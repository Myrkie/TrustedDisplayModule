package com.myrkur

import android.content.Context
import android.provider.Settings
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

object TrustedDisplayHook {
    private const val TAG = "TrustedDisplay/TrustedDisplay"
    private const val OWN_CONTENT_ONLY = 1 shl 3
    private const val SHOULD_SHOW_SYSTEM_DECORATIONS = 1 shl 9
    private const val TRUSTED = 1 shl 10
    private const val OWN_DISPLAY_GROUP = 1 shl 11
    private const val FORCE_DESKTOP_MODE_ON_EXTERNAL_DISPLAYS_KEY = "force_desktop_mode_on_external_displays"
    private fun isForceDesktopModeEnabled(service: Any): Boolean {
        return try {
            val context = XposedHelpers.getObjectField(service, "mContext") as? Context ?: return false

            Settings.Global.getInt(context.contentResolver, FORCE_DESKTOP_MODE_ON_EXTERNAL_DISPLAYS_KEY, 0) == 1
        } catch (t: Throwable) {
            XposedBridge.log("$TAG: Failed to read force desktop setting: $t")
            false
        }
    }
    fun install(lpparam: XC_LoadPackage.LoadPackageParam) {
        val loader = lpparam.classLoader

        val dmsClass = XposedHelpers.findClass("com.android.server.display.DisplayManagerService", loader)
        val callbackClass = XposedHelpers.findClass("android.hardware.display.IVirtualDisplayCallback", loader)
        val projectionClass = XposedHelpers.findClass("android.media.projection.IMediaProjection", loader)
        val surfaceClass = XposedHelpers.findClass("android.view.Surface", loader)
        val configClass = XposedHelpers.findClass("android.hardware.display.VirtualDisplayConfig", loader)

        XposedHelpers.findAndHookMethod(dmsClass,
            "createVirtualDisplayInternal",
            callbackClass,
            projectionClass,
            Int::class.javaPrimitiveType!!,
            String::class.java,
            surfaceClass,
            Int::class.javaPrimitiveType!!,
            configClass,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    try {
                        val uid = param.args[2]
                        val packageName = param.args[3] as? String
                        val flags = param.args[5] as? Int ?: return

                        val diagnostic = "Virtual display request: uid=$uid " +
                                    "package=$packageName " +
                                    "flags=0x${flags.toString(16)} " +
                                    "ownContentOnly=${(flags and OWN_CONTENT_ONLY) != 0}"

                        XposedBridge.log("$TAG: $diagnostic")

                        if (packageName != "io.github.jqssun.displaymirror") return

                        if (!isForceDesktopModeEnabled(param.thisObject)) {
                            XposedBridge.log("$TAG: Skipping patch: force_desktop_mode_on_external_displays is disabled")
                            return
                        }

                        val added = TRUSTED or SHOULD_SHOW_SYSTEM_DECORATIONS or OWN_DISPLAY_GROUP

                        val updatedFlags = flags or added
                        if (updatedFlags == flags) return

                        param.args[5] = updatedFlags

                        val message = "PATCHED: uid=$uid package=$packageName " +
                                    "old=0x${flags.toString(16)} " +
                                    "new=0x${updatedFlags.toString(16)}"

                        XposedBridge.log("$TAG: $message")

                    } catch (t: Throwable) {
                        XposedBridge.log(t)
                    }
                }
            }
        )
    }
}