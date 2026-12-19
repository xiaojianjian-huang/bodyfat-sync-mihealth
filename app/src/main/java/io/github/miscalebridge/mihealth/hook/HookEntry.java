package io.github.miscalebridge.mihealth.hook;

import android.app.Application;
import android.content.Context;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import io.github.miscalebridge.mihealth.bridge.SyncEngine;
import io.github.miscalebridge.mihealth.bridge.LogUtil;

/**
 * v21 模块入口（openScale 官方协议版）。
 *
 * 数据源改为 openScale 官方同步协议：openScale 称重保存后用显式组件启动
 * com.health.openscale.sync 的 SyncService，由其解析数据并投递到共享目录。
 * 因此本模块不再 hook 体脂秤 App，只需 hook 小米健康：
 *   - com.mi.health 主进程 Application.attach 后启动 SyncEngine，
 *     轮询共享目录 trigger、零 root 反射调用小米健康私有 API 写入。
 *
 * 与 v20(miuix) 共存：包名不同(com.health.openscale.sync)、共享目录不同
 * (openscale_bridge)、日志不同(openscale_*)，互不干扰。
 */
public class HookEntry implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if ("com.mi.health".equals(lpparam.packageName)) {
            installMiHealth(lpparam);
        }
    }

    private void installMiHealth(final XC_LoadPackage.LoadPackageParam lpparam) {
        LogUtil.log("Hook", "[openscale] 命中 com.mi.health, 进程=" + lpparam.processName);
        String proc = lpparam.processName;
        boolean isMain = (proc == null || proc.equals("com.mi.health"));
        if (!isMain) {
            LogUtil.log("Hook", "[openscale] 非主进程(" + proc + "), 跳过引擎初始化");
            return;
        }
        try {
            XposedHelpers.findAndHookMethod(Application.class, "attach", Context.class,
                    new XC_MethodHook() {
                        @Override protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                            Context ctx = (Context) p.thisObject;
                            LogUtil.setContext(ctx);
                            LogUtil.log("Hook", "[openscale] Application.attach 触发, 初始化同步引擎");
                            SyncEngine.init(ctx, lpparam.classLoader);
                        }
                    });
            LogUtil.log("Hook", "[openscale] Application.attach hook 注册成功");
        } catch (Throwable e) {
            String m = e.getMessage();
            LogUtil.log("Hook", "[openscale] hook Application.attach 失败: "
                    + (m == null ? e.getClass().getSimpleName() : m));
        }
    }
}
