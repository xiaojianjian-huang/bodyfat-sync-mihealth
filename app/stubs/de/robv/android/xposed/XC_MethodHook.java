package de.robv.android.xposed;
public abstract class XC_MethodHook {
    /** findAndHookMethod 的返回类型，真实框架里是 XC_MethodHook$Unhook。 */
    public static class Unhook {}
    public static class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        public Object getResult() { return null; }
        public void setResult(Object o) {}
    }
    protected void beforeHookedMethod(MethodHookParam p) throws Throwable {}
    protected void afterHookedMethod(MethodHookParam p) throws Throwable {}
}
