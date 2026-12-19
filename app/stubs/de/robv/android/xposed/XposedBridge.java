package de.robv.android.xposed;

import java.util.Set;

public class XposedBridge {
    public static void log(String s) {}
    public static Set<XC_MethodHook.Unhook> hookAllMethods(Class<?> c, String n, XC_MethodHook cb) { return null; }
}
