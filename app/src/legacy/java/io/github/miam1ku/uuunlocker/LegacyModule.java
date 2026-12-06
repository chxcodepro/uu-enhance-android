package io.github.miam1ku.uuunlocker;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Legacy Xposed entry, including LSPosed 1.9.2 (API 100). */
public final class LegacyModule implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam param) {
        if (!Engine.TARGET.equals(param.packageName)) {
            return;
        }
        HookRuntime runtime = new LegacyRuntime();
        Xlog.attach(runtime);
        Xlog.i("传统模块已加载: process=" + param.processName
                + " api=" + XposedBridge.getXposedVersion());
        Engine.start(runtime, param.classLoader, param.appInfo);
    }
}
