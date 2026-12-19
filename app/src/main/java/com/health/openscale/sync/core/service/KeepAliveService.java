package com.health.openscale.sync.core.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

/**
 * v30：常驻保活前台服务。
 * 作用：让本 App 进程保持存活，使静态注册的 MeasurementSyncReceiver 能稳定收到称重广播
 *       （MIUI 等国产 ROM 会冻结/杀掉后台进程，进程死了静态广播就送不到）。
 * 通知用 IMPORTANCE_MIN 静默常驻，用户可在通知栏看到但不会横幅打扰；DMIUI 下建议加入
 * 自启动白名单 + 电池不优化 + 后台运行，以获得最佳保活效果。
 */
public class KeepAliveService extends Service {
    private static final int FG_ID = 2101;
    private static final String CHANNEL = "openscale_keepalive";

    @Override public void onCreate() {
        super.onCreate();
        startForegroundCompat();
    }

    private void startForegroundCompat() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL,
                        "体脂同步保活", NotificationManager.IMPORTANCE_MIN);
                ch.setDescription("保持同步服务后台运行，可安全隐藏");
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    ? new Notification.Builder(this, CHANNEL)
                    : new Notification.Builder(this);
            b.setContentTitle("体脂同步服务")
                    .setContentText("后台运行中，称重后自动同步")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) b.setPriority(Notification.PRIORITY_MIN);
            startForeground(FG_ID, b.build());
        } catch (Throwable ignore) {}
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForegroundCompat();
        // START_STICKY：进程被系统回收后尽量自动重建；force stop 除外（系统机制）
        return START_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
