package io.github.miam1ku.uuunlocker;

import org.junit.Test;

import static org.junit.Assert.*;

/** Regression coverage for shared semantics across both Xposed runtimes. */
public class HookCallTest {
    @Test
    public void afterCallbackReceivesActivityReceiverWithoutChangingResult() {
        Object receiver = new Object();
        HookCall call = new HookCall(receiver, new Object[0], "original");
        call.apply(invocation -> assertSame(receiver, invocation.thisObject));
        assertEquals("original", call.result);
        assertFalse(call.skipOriginal);
    }

    @Test
    public void constructorArgumentsReachOriginalWithoutSkippingIt() {
        Object[] original = {1, "name", 0L};
        HookCall call = new HookCall(original, null);
        call.apply(invocation -> invocation.setArgs(new Object[]{3, "name", 4102444799L}));
        assertArrayEquals(new Object[]{3, "name", 4102444799L}, original);
        assertFalse(call.skipOriginal);
    }

    @Test
    public void nullResultStillSkipsOriginalVoidMethod() {
        HookCall call = new HookCall(new Object[0], null);
        call.apply(invocation -> invocation.setResult(null));
        assertTrue(call.skipOriginal);
        assertNull(call.result);
    }

    @Test
    public void afterCallbackCanReplaceOriginalResult() {
        HookCall call = new HookCall(new Object[]{"key"}, false);
        call.apply(invocation -> {
            assertEquals(false, invocation.getResult());
            invocation.setResult(true);
        });
        assertEquals(true, call.result);
    }

    @Test
    public void failedBeforeCallbackRestoresArgumentsAndCallsOriginal() {
        Object[] original = {"preserved"};
        HookCall call = new HookCall(original, null);
        call.apply(invocation -> {
            invocation.setArgs(new Object[]{"changed"});
            invocation.setResult("replacement");
            throw new IllegalStateException("Module callback failed");
        });
        assertArrayEquals(new Object[]{"preserved"}, original);
        assertNull(call.result);
        assertFalse(call.skipOriginal);
    }

    @Test
    public void failedAfterCallbackPreservesOriginalResult() {
        HookCall call = new HookCall(new Object[0], "original");
        call.apply(invocation -> {
            invocation.setResult("replacement");
            throw new IllegalStateException("Module callback failed");
        });
        assertEquals("original", call.result);
        assertFalse(call.skipOriginal);
    }
}
