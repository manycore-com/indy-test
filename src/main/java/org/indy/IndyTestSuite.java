package org.indy;

import java.lang.invoke.*;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.concurrent.Callable;
import java.util.function.*;

public class IndyTestSuite {

    /* ===================== Group 1: Lambdas ===================== */

    // 1. No capture, void return
    static void lambdaNoCapture() {
        Runnable r = () -> {};
        r.run();
    }

    // 2. Capture reference and primitive
    static void lambdaCaptureRefAndPrim() {
        String s = "hi"; int n = 5;
        Runnable r = () -> { System.out.print(s + n); };
        r.run();
    }

    // 3. Returns a value
    static void lambdaReturnValue() throws Exception {
        Callable<Integer> c = () -> 42;
        System.out.println(c.call());
    }

    // 4. Checked throws
    @FunctionalInterface interface Thrower { void go() throws Exception; }
    static void lambdaCheckedThrows() {
        Thrower t = () -> { if (System.nanoTime() < 0) throw new Exception(); };
        try { t.go(); } catch (Exception ignored) {}
    }

    // 5. Primitive SAM (IntUnaryOperator)
    static void lambdaPrimitiveSam() {
        IntUnaryOperator f = x -> x + 1;
        System.out.println(f.applyAsInt(7));

    }

    // 6. Serializable / intersection (altMetafactory)
    static void lambdaSerializable() {
        interface SR extends Runnable, java.io.Serializable {}
        SR r = () -> {};
        r.run();
    }


    /* ===================== Group 2: String Concat ===================== */

    // 1. Simple var concat
    static void concatSimpleVar() {
        String who = "World";
        String msg = "Hello " + who;
        System.out.println(msg);
    }

    // 2. Literals and vars
    static void concatLiteralsAndVars() {
        String a = "A", b = "B";
        String msg = a + ":" + b;
        System.out.println(msg);
    }

    // 3. With primitive
    static void concatWithPrimitive() {
        int n = 42;
        String msg = "Answer=" + n;
        System.out.println(msg);
    }

    // 4. Multiple arguments
    static void concatMultiArgs() {
        String msg = "X" + 1 + "Y" + 2.5 + "Z";
        System.out.println(msg);
    }


    /* ===================== Group 3: Nested ===================== */

    // 1. Lambda returns another lambda
    static void nestedLambdaReturnsLambda() {
        Supplier<Runnable> sup = () -> (() -> System.out.println("inner"));
        sup.get().run();
    }

    // 2. Lambda with concat inside
    static void nestedLambdaWithConcatInside() {
        String who = "nested";
        Runnable r = () -> System.out.println("Hi " + who);
        r.run();
    }

    // 3. Concat result passed into a lambda
    static void nestedConcatThenLambda() {
        String a = "foo", b = "bar";
        String combined = a + b;
        Runnable r = () -> System.out.println(combined);
        r.run();
    }
    static void lambdaCallableConcat() throws Exception {
        Callable<Integer> c = () -> 42;
        String msg = "Answer=" + c.call();
        System.out.println(msg);
    }

    static void lambdaRunnableConcatObject() {
        Runnable r = () -> {};
        String msg = "Runnable obj=" + r; // triggers concat indy
        System.out.println(msg);
    }
    // 5. Primitive SAM (IntUnaryOperator)
    static void unaryOp() {
        UnaryOperator<String> f = s -> s + " world";
        System.out.println(f.apply("hello")); // hello world

    }
    static void unaryOp2() {
        UnaryOperator<String> f = s -> s + " world" + 1;
        String msg = "Greeting=" + f.apply("hello"); // triggers concat indy
        System.out.println(msg); // hello world

    }


    /* ===================== Group 5: MethodHandle ===================== */

    public static int addImpl(int a, int b) {
        return a + b;
    }

    static void methodHandleDirectCall() throws Throwable {
        MethodHandle addMH = MethodHandles.lookup().findStatic(
                IndyTestSuite.class, "addImpl",
                MethodType.methodType(int.class, int.class, int.class));

        int result = (int) addMH.invokeExact(2, 3);
        System.out.println("MethodHandle direct call: " + result); // 5
    }

    /* ===================== Group 6: Proxy ===================== */

    interface Adder { int add(int a, int b); }

    static void proxyWithMethodHandle() throws Throwable {
        MethodHandle addMH = MethodHandles.lookup().findStatic(
                IndyTestSuite.class, "addImpl",
                MethodType.methodType(int.class, int.class, int.class));

        InvocationHandler handler = (proxy, method, args) ->
                (Integer) addMH.invokeExact((int) args[0], (int) args[1]);

        Adder proxy = (Adder) Proxy.newProxyInstance(
                IndyTestSuite.class.getClassLoader(),
                new Class<?>[]{Adder.class},
                handler);

        System.out.println("Proxy add: " + proxy.add(2, 3)); // 5
    }
    // Example 2: Plain Proxy without MethodHandle
    static void proxyPlain() {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("add".equals(method.getName())) {
                return (int) args[0] + (int) args[1]; // implement directly
            }
            throw new UnsupportedOperationException("Unknown method: " + method);
        };

        Adder proxy = (Adder) Proxy.newProxyInstance(
                IndyTestSuite.class.getClassLoader(),
                new Class<?>[]{Adder.class},
                handler);

        System.out.println("Proxy (plain) add: " + proxy.add(10, 20)); // 30
    }

    public static void main(String[] args) throws Throwable {
        // Group 1: Lambdas
        lambdaNoCapture();
        lambdaCaptureRefAndPrim();
        lambdaReturnValue();
        lambdaCheckedThrows();
        lambdaPrimitiveSam();
        lambdaSerializable();

        // Group 2: String Concat
        concatSimpleVar();
        concatLiteralsAndVars();
        concatWithPrimitive();
        concatMultiArgs();

        // Group 3: Nested
        nestedLambdaReturnsLambda();
        nestedLambdaWithConcatInside();
        nestedConcatThenLambda();
        lambdaCallableConcat();
        lambdaRunnableConcatObject();
        unaryOp();
        unaryOp2();

        // Group 4: Dynamic Call Site
        JRubyLike.runDemo();

        // Group 5: MethodHandle
        methodHandleDirectCall();

        // Group 6: Proxy
        proxyWithMethodHandle();
        proxyPlain();
    }
}