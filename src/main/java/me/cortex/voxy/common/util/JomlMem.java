package me.cortex.voxy.common.util;

import org.joml.*;

import static org.lwjgl.system.MemoryUtil.*;

/**
 * Replacements for JOML's {@code getToAddress}/{@code setFromAddress}.
 * <p>
 * Those JOML methods go through {@code MemUtil.MemUtilUnsafe}, whose static initialiser
 * verifies that the matrix/vector fields are laid out contiguously in declaration order.
 * On HotSpot for macOS (JDK 15 to 24) the field layout puts {@code Matrix4f.m00} after
 * {@code m33}, the check fails, and every address-based JOML call throws
 * {@code NoClassDefFoundError: Could not initialize class org.joml.MemUtil$MemUtilUnsafe}.
 * Writing element by element has no layout dependency. Layouts match JOML's own
 * (column-major matrices, x/y/z/w vectors).
 */
public final class JomlMem {
    private JomlMem() {}

    public static void put(Matrix4fc m, long addr) {
        memPutFloat(addr,      m.m00()); memPutFloat(addr + 4,  m.m01()); memPutFloat(addr + 8,  m.m02()); memPutFloat(addr + 12, m.m03());
        memPutFloat(addr + 16, m.m10()); memPutFloat(addr + 20, m.m11()); memPutFloat(addr + 24, m.m12()); memPutFloat(addr + 28, m.m13());
        memPutFloat(addr + 32, m.m20()); memPutFloat(addr + 36, m.m21()); memPutFloat(addr + 40, m.m22()); memPutFloat(addr + 44, m.m23());
        memPutFloat(addr + 48, m.m30()); memPutFloat(addr + 52, m.m31()); memPutFloat(addr + 56, m.m32()); memPutFloat(addr + 60, m.m33());
    }

    public static void put(Vector2fc v, long addr) {
        memPutFloat(addr, v.x()); memPutFloat(addr + 4, v.y());
    }

    public static void put(Vector3fc v, long addr) {
        memPutFloat(addr, v.x()); memPutFloat(addr + 4, v.y()); memPutFloat(addr + 8, v.z());
    }

    public static void put(Vector4fc v, long addr) {
        memPutFloat(addr, v.x()); memPutFloat(addr + 4, v.y()); memPutFloat(addr + 8, v.z()); memPutFloat(addr + 12, v.w());
    }

    public static void put(Vector2ic v, long addr) {
        memPutInt(addr, v.x()); memPutInt(addr + 4, v.y());
    }

    public static void put(Vector3ic v, long addr) {
        memPutInt(addr, v.x()); memPutInt(addr + 4, v.y()); memPutInt(addr + 8, v.z());
    }

    public static void put(Vector4ic v, long addr) {
        memPutInt(addr, v.x()); memPutInt(addr + 4, v.y()); memPutInt(addr + 8, v.z()); memPutInt(addr + 12, v.w());
    }

    public static Vector3f get(long addr, Vector3f dest) {
        return dest.set(memGetFloat(addr), memGetFloat(addr + 4), memGetFloat(addr + 8));
    }

    public static Vector4f get(long addr, Vector4f dest) {
        return dest.set(memGetFloat(addr), memGetFloat(addr + 4), memGetFloat(addr + 8), memGetFloat(addr + 12));
    }
}
