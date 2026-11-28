package com.yans.LsEngine.impl.core

import java.lang.reflect.Executable
import com.yans.LsEngine.util.Log
import com.yans.LsEngine.util.Utils
import com.yans.LsEngine.nativebridge.HookBridge

/**
 * Engine responsible for scanning and deoptimizing prebuilt framework methods. Ensures that hooks
 * placed on heavily inlined methods are respected by the ART runtime.
 */
object LsEngineDeopter {

    private const val TAG = "LsEngineDeopter"

    @JvmStatic
    fun deoptMethods(where: String, cl: ClassLoader?) {
        val targets = LsEngineInlinedCallers.get(where)
        if (targets.isEmpty()) return

        val searchClassLoader = cl ?: ClassLoader.getSystemClassLoader()

        for (target in targets) {
            runCatching {
                    val clazz = Class.forName(target.className, false, searchClassLoader)
                    val executable: Executable =
                        if (target.isConstructor) {
                            clazz.getDeclaredConstructor(*target.params)
                        } else {
                            clazz.getDeclaredMethod(target.methodName, *target.params)
                        }

                    // Allow access if restricted and pass to the native bridge
                    executable.isAccessible = true
                    HookBridge.deoptimizeMethod(executable)
                }
                .onFailure {
                    Log.v(
                        TAG,
                        "Skipping deopt for ${target.className}#${target.methodName}: ${it.message}",
                    )
                }
        }
    }

    fun deoptBootMethods() {
        deoptMethods(LsEngineInlinedCallers.KEY_BOOT_IMAGE, null)
    }

    @JvmStatic
    fun deoptResourceMethods() {
        if (Utils.isMIUI) {
            deoptMethods(LsEngineInlinedCallers.KEY_BOOT_IMAGE_MIUI_RES, null)
        }
    }

    fun deoptSystemServerMethods(sysCL: ClassLoader) {
        deoptMethods(LsEngineInlinedCallers.KEY_SYSTEM_SERVER, sysCL)
    }
}
