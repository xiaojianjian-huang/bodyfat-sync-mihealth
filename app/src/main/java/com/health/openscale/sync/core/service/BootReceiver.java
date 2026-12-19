package com.health.openscale.sync.core.service;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * v30：开机/升级自启接收器。
 * 目的：系统启动后拉起常驻保活服务，让 MeasurementSyncReceiver 所在进程尽量常驻，
 *       从而称重广播能稳定送达（MIUI 等国产 ROM 对静态广播有抑制）。
 *
 * 注意：Android 对「用户主动强制停止(force stop)」的 App，所有组件都被禁用，
 *       开机广播也不会送达——这种情况只能用户手动打开一次 App 恢复，属系统机制。
 */
public class BootReceiver extends BroadcastReceiver {
    private static final String SYNC_PKG = "com.health.openscale.sync";
    private static final String KEEP_SERVICE = "com.health.openscale.sync.core.service.KeepAliveService";

    @Override
    public void onReceive(Context context, Intent intent) {
        startKeepAlive(context);
    }

    public static void startKeepAlive(Context context) {
        try {
            Intent i = new Intent();
            i.setComponent(new ComponentName(SYNC_PKG, KEEP_SERVICE));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i);
            } else {
                context.startService(i);
            }
        } catch (Throwable ignore) {}
    }
}
