package io.github.miam1ku.uuunlocker;

import android.util.Log;

import java.lang.reflect.Executable;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;

final class LegacyRuntime implements HookRuntime {
    @Override
    public void hook(Executable member, Callback before, Callback after) {
        XposedBridge.hookMethod(member, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                HookCall call = new HookCall(param.thisObject, param.args, null);
                call.apply(before);
                if (call.skipOriginal) {
                    param.setResult(call.result);
                }
            }

            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.hasThrowable()) {
                    return;
                }
                HookCall call = new HookCall(param.thisObject, param.args, param.getResult());
                call.apply(after);
                if (call.skipOriginal) {
                    param.setResult(call.result);
                }
            }
        });
    }

    @Override
    public void log(int priority, String message, Throwable error) {
        String text = "[" + Xlog.TAG + "] " + message;
        if (error != null) {
            text += "\n" + Log.getStackTraceString(error);
        }
        XposedBridge.log(text);
    }
}
