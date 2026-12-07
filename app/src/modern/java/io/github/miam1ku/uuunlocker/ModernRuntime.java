package io.github.miam1ku.uuunlocker;

import java.lang.reflect.Executable;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;

final class ModernRuntime implements HookRuntime {
    private final XposedModule module;

    ModernRuntime(XposedModule module) {
        this.module = module;
    }

    @Override
    public void hook(Executable member, Callback before, Callback after) {
        module.hook(member)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    HookCall call = new HookCall(chain.getThisObject(), chain.getArgs().toArray(), null);
                    call.apply(before);
                    if (!call.skipOriginal) {
                        call.result = chain.proceed(call.args);
                    }
                    call.apply(after);
                    return call.result;
                });
    }

    @Override
    public void log(int priority, String message, Throwable error) {
        if (error == null) {
            module.log(priority, Xlog.TAG, message);
        } else {
            module.log(priority, Xlog.TAG, message, error);
        }
    }
}
