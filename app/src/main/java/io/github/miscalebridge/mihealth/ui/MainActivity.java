package io.github.miscalebridge.mihealth.ui;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.health.openscale.sync.core.service.BootReceiver;

import java.io.File;
import java.io.FileOutputStream;

import io.github.miscalebridge.mihealth.bridge.LogUtil;

/**
 * 体脂自动同步至小米健康（v30）说明 + 手动同步 + 日志开关。
 *
 * v30 新增：
 *  - 开机自启 + 常驻前台保活服务，减少模块被后台清理导致广播收不到的问题；
 *  - 日志开关（默认关闭），需要排查时在此打开，避免产生大量日志。
 */
public class MainActivity extends Activity {
    private static final String SYNC_PKG = "com.health.openscale.sync";
    private static final String SYNC_SERVICE = "com.health.openscale.sync.core.service.SyncService";
    private static final String LOG_ON = "/data/data/com.health.openscale.sync/files/log_enabled";
    private static final String LOG_ON_HOOK = "/data/data/com.mi.health/files/openscale_bridge/log_enabled";

    private Button logBtn;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LogUtil.setContext(this);

        // v30：进入页面即拉起常驻保活服务（进程常驻，静态广播才稳定可达）
        BootReceiver.startKeepAlive(this);

        TextView tv = new TextView(this);
        tv.setTextSize(15);
        tv.setPadding(40, 40, 40, 40);
        tv.setText("体脂自动同步至小米健康 v30\n\n"
                + "数据源：openScale 官方协议 + 电子秤 App 广播，两种都支持。\n\n"
                + "· 自动同步：称重保存后自动同步，无需操作。\n"
                + "· 手动同步：点本图标或下方按钮，检查并同步最近一条完整数据。\n"
                + "· 已同步过的数据不会重复写入，会提示已同步过。\n\n"
                + "后台保活：首次安装后建议打开一次本 App 并允许后台运行；"
                + "在系统设置里给本 App 开启「自启动」「后台运行」「不优化电池」，"
                + "避免被清理后收不到称重广播。\n\n"
                + "配置：LSPosed 启用本模块，作用域勾选「小米运动健康(com.mi.health)」。\n\n"
                + "日志：默认关闭。需要排查时打开下方开关，日志在 "
                + "Download/openscale_sync.log（模块）、"
                + "Download/mihealth_hook_openscale.log（hook）。");

        Button syncBtn = new Button(this);
        syncBtn.setText("立即同步最近一条");
        syncBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { triggerManualSync(); }
        });

        logBtn = new Button(this);
        refreshLogBtnText();
        logBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleLogSwitch(); }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(tv);
        root.addView(syncBtn);
        root.addView(logBtn);
        setContentView(root);

        // 点桌面图标进入即手动同步一次
        triggerManualSync();
    }

    private void refreshLogBtnText() {
        boolean on = new File(LOG_ON).exists();
        logBtn.setText(on ? "调试日志：已开启（点此关闭）" : "调试日志：已关闭（点此开启）");
    }

    /** 切换日志开关：桌面进程直接写私有文件；hook 进程目录需 root 写入。 */
    private void toggleLogSwitch() {
        boolean turnOn = !new File(LOG_ON).exists();
        try {
            File f = new File(LOG_ON);
            File p = f.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            if (turnOn) {
                FileOutputStream fos = new FileOutputStream(f, false);
                try { fos.write("1".getBytes("UTF-8")); } finally { fos.close(); }
            } else {
                if (f.exists()) f.delete();
            }
        } catch (Throwable e) {
            Toast.makeText(this, "写开关失败：" + safe(e), Toast.LENGTH_SHORT).show();
            return;
        }
        // hook 进程开关文件在小米健康私有目录，root 同步
        String cmd = turnOn
                ? "mkdir -p '/data/data/com.mi.health/files/openscale_bridge'; touch '" + LOG_ON_HOOK + "'"
                : "rm -f '" + LOG_ON_HOOK + "'";
        su(cmd);
        refreshLogBtnText();
        Toast.makeText(this, turnOn ? "调试日志已开启" : "调试日志已关闭", Toast.LENGTH_SHORT).show();
    }

    /** 仅触发手动同步；结果 Toast 由 SyncService 统一弹出，避免重复。 */
    private void triggerManualSync() {
        try {
            Intent i = new Intent();
            i.setComponent(new ComponentName(SYNC_PKG, SYNC_SERVICE));
            i.putExtra("mode", "manual");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
            else startService(i);
        } catch (Throwable e) {
            String m = e.getMessage();
            Toast.makeText(this, "触发失败：" + (m == null ? e.getClass().getSimpleName() : m),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static int su(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", cmd});
            java.io.InputStream is = p.getInputStream();
            byte[] buf = new byte[4096];
            while (is.read(buf) != -1) { /* drain */ }
            p.getErrorStream().close();
            return p.waitFor();
        } catch (Throwable e) { return -1; }
    }

    private static String safe(Throwable e) {
        String m = e.getMessage();
        return (m == null || m.length() == 0) ? e.getClass().getSimpleName() : m;
    }
}
