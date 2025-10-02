package org.indy;

import java.lang.invoke.*;

public class JRubyLike {

    // A mutable call site (like JRuby’s dynamic method call site)
    private static final MutableCallSite SITE =
            new MutableCallSite(MethodType.methodType(void.class));

    // Bootstrap method — if we had real invokedynamic, JVM would call this
    public static CallSite bsm(MethodHandles.Lookup lookup, String name, MethodType type) throws Throwable {
        // Initially link to targetA
        SITE.setTarget(lookup.findStatic(JRubyLike.class, "targetA", MethodType.methodType(void.class)));
        return SITE;
    }

    public static void targetA() {
        System.out.println("Dynamic site → targetA");
    }

    public static void targetB() {
        System.out.println("Dynamic site → targetB");
    }

    // Demo method to show the behavior
    public static void runDemo() throws Throwable {
        MethodHandle mh = SITE.dynamicInvoker();

        // First call: goes to targetA
        mh.invokeExact();

        // Retarget site to point to targetB
        SITE.setTarget(MethodHandles.lookup().findStatic(
                JRubyLike.class, "targetB", MethodType.methodType(void.class)));
        MutableCallSite.syncAll(new MutableCallSite[]{SITE});

        // Second call: now goes to targetB
        mh.invokeExact();
    }
}
