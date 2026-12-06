package io.github.miam1ku.uuunlocker;

import java.lang.reflect.Executable;

/** Shared hook operations; framework APIs live exclusively in their build flavor. */
interface HookRuntime {
    interface Callback {
        void run(HookCall call) throws Throwable;
    }

    void hook(Executable member, Callback before, Callback after);

    void log(int priority, String message, Throwable error);
}
