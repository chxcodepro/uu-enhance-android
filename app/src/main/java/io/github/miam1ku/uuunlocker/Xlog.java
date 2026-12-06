package io.github.miam1ku.uuunlocker;

import android.util.Log;

/** 统一日志，由各构建变体写入对应框架的模块日志。 */
final class Xlog {

    static final String TAG = "UUUnlock";

    private static volatile HookRuntime sMod;

    private Xlog() {
    }

    static void attach(HookRuntime mod) {
        sMod = mod;
    }

    static void i(String msg) {
        try {
            HookRuntime mod = sMod;
            if (mod != null) {
                mod.log(Log.INFO, msg, null);
            }
        } catch (Throwable ignored) {
        }
    }

    static void e(String msg, Throwable t) {
        try {
            HookRuntime mod = sMod;
            if (mod != null) {
                mod.log(Log.ERROR, msg, t);
            }
        } catch (Throwable ignored) {
        }
    }
}
