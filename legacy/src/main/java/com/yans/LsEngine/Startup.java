package com.yans.LsEngine;

import com.yans.LsEngine.ipc.IFrameworkService;
import com.yans.LsEngine.util.Utils;
import com.yans.LsEngine.impl.core.LsEngineStartup;
import com.yans.LsEngine.impl.di.LsEngineBootstrap;
import com.yans.LsEngine.legacy.LegacyDelegateImpl;

import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedInit;

public class Startup {

    public static void bootstrapXposed(boolean systemServerStarted) {
        try {
            LsEngineStartup.bootstrap(XposedInit.startsSystemServer, systemServerStarted);
            XposedInit.loadLegacyModules();
        } catch (Throwable t) {
            Utils.logE("Error during framework initialization", t);
        }
    }

    public static void initXposed(boolean isSystem, String processName, String appDir, IFrameworkService service) {
        // Establish the Dependency Injection contract
        LsEngineBootstrap.INSTANCE.init(new LegacyDelegateImpl());

        // Initialize legacy resources and state
        XposedBridge.initXResources();
        XposedInit.startsSystemServer = isSystem;

        // Hand off execution to the modern framework initialization
        LsEngineStartup.init(isSystem, processName, appDir, service);
    }
}
