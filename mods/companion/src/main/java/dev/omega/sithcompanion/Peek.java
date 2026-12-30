package dev.omega.sithcompanion;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

/** Private fields of Forge's launcher. It is loaded before any mod, so a mixin cannot reach it. */
final class Peek {
    private static final Unsafe UNSAFE;

    static {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            UNSAFE = (Unsafe) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Peek() {}

    private static long at(Object of, String field) throws NoSuchFieldException {
        for (Class<?> c = of.getClass(); c != null; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) if (f.getName().equals(field)) return UNSAFE.objectFieldOffset(f);
        throw new NoSuchFieldException(of.getClass().getName() + "." + field);
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Object of, String field) throws ReflectiveOperationException {
        return (T) UNSAFE.getObject(of, at(of, field));
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Class<?> of, String field) throws ReflectiveOperationException {
        Field f = of.getDeclaredField(field);
        return (T) UNSAFE.getObject(UNSAFE.staticFieldBase(f), UNSAFE.staticFieldOffset(f));
    }

    static int number(Object of, String field) throws ReflectiveOperationException {
        return UNSAFE.getInt(of, at(of, field));
    }

    static void set(Object of, String field, Object value) throws ReflectiveOperationException {
        UNSAFE.putObjectVolatile(of, at(of, field), value);
    }

    static Object blank(Class<?> type) throws InstantiationException {
        return UNSAFE.allocateInstance(type);
    }
}
