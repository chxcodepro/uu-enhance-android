package io.github.miam1ku.uuunlocker;

import java.util.Arrays;
import java.util.List;

/** Mutable invocation shared by the legacy callbacks and modern interceptor. */
final class HookCall {
    final Object thisObject;
    final Object[] args;
    Object result;
    boolean skipOriginal;

    HookCall(Object[] args, Object result) {
        this(null, args, result);
    }

    HookCall(Object thisObject, Object[] args, Object result) {
        this.thisObject = thisObject;
        this.args = args;
        this.result = result;
    }

    Object getArg(int index) {
        return args[index];
    }

    List<Object> getArgs() {
        return Arrays.asList(args);
    }

    void setArgs(Object[] values) {
        if (values.length != args.length) {
            throw new IllegalArgumentException("Hook argument count changed");
        }
        System.arraycopy(values, 0, args, 0, args.length);
    }

    Object getResult() {
        return result;
    }

    void setResult(Object value) {
        result = value;
        skipOriginal = true;
    }

    /** A failed module callback must preserve the app's arguments and result. */
    void apply(HookRuntime.Callback callback) {
        if (callback == null) {
            return;
        }
        Object[] savedArgs = args.clone();
        Object savedResult = result;
        boolean savedSkip = skipOriginal;
        try {
            callback.run(this);
        } catch (Throwable error) {
            System.arraycopy(savedArgs, 0, args, 0, args.length);
            result = savedResult;
            skipOriginal = savedSkip;
            Xlog.e("hook 回调异常，保留应用原行为", error);
        }
    }
}
