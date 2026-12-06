package io.github.miam1ku.uuunlocker;

import java.util.zip.ZipFile;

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
        // LSPatch replaces the app class loader after this callback and already
        // loads our embedded modern module. Do not scan the bootstrap loader.
        if (param.appInfo != null && hasEmbeddedModule(param.appInfo.sourceDir)) {
            Xlog.i("检测到已内嵌模块的 LSPatch 独立版，跳过外部模块，避免重复 hook");
            return;
        }
        Engine.start(runtime, param.classLoader, param.appInfo);
    }

    private static boolean hasEmbeddedModule(String apkPath) {
        if (apkPath == null) {
            return false;
        }
        try (ZipFile apk = new ZipFile(apkPath)) {
            return apk.getEntry("assets/lspatch/modules/io.github.miam1ku.uuunlocker.apk") != null;
        } catch (Exception error) {
            Xlog.e("检查内嵌模块失败，继续传统模块初始化", error);
            return false;
        }
    }
}
