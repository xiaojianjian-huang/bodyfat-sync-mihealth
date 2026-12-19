package com.health.openscale.sync.core.service;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.Date;

/**
 * v29：PR 广播协议接收器 —— 收到广播后「直接完成投递」，不再启动 SyncService。
 *
 * 背景（v28 及以前的致命缺陷）：
 *   旧版 Receiver 收到广播后调用 startForegroundService(SyncService) 来投递数据。
 *   Android 12+ 严格限制「后台启动前台服务」：模块 App 退到后台时，系统抛
 *   ForegroundServiceStartNotAllowedException，降级 startService 同样被拒 →
 *   数据投递链路断裂，广播发了但模块没处理。表现为「隔一会儿再称就不同步」。
 *
 * v29 修复：
 *   BroadcastReceiver 由系统直接唤醒，不受后台启动服务限制。因此把「解析→投递→拉起 hook」
 *   全部内联到 Receiver 里，用 goAsync() 在线程中同步完成，彻底绕开 Service 启动限制。
 *
 * 协议（PR 参考实现）：
 *   action = com.example.dianzicheng.action.MEASUREMENT_SYNC
 *   extras: version, id, timestamp_ms, values_json
 *   values_json: builtin.weight/body_fat/water/muscle(kg)/protein/bone/bmi/impedance/lbm
 *   关键口径：PR 的 builtin.muscle 是公斤，映射为引擎认识的 lbm(肌肉公斤)，避免被当百分比再乘体重。
 */
public class MeasurementSyncReceiver extends BroadcastReceiver {
    private static final String TAG = "OsPrReceiver";

    public static final String ACTION = "com.example.dianzicheng.action.MEASUREMENT_SYNC";

    private static final String DIR = "/data/data/com.mi.health/files/openscale_bridge";
    private static final String TRIGGER = DIR + "/trigger";
    private static final String PAYLOAD = DIR + "/payload.txt";
    private static final String LOCAL_PAYLOAD = "/data/data/com.health.openscale.sync/files/payload.txt";
    private static final String LAST_COMPLETE = "/data/data/com.health.openscale.sync/files/last_complete.txt";

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (intent == null || !ACTION.equals(intent.getAction())) return;
        final String valuesJson = intent.getStringExtra("values_json");
        final long ts = intent.getLongExtra("timestamp_ms", 0L);
        final String mid = intent.getStringExtra("id");
        final int ver = intent.getIntExtra("version", 0);
        log(context, "接收", "收到 PR 广播 v" + ver + " id=" + mid + " ts=" + ts
                + " valuesLen=" + (valuesJson == null ? 0 : valuesJson.length()));
        if (valuesJson == null || ts <= 0) {
            log(context, "接收", "values_json 或 timestamp_ms 缺失, 忽略");
            return;
        }

        // 用 goAsync 拿到 PendingResult，在线程里完成 su 写文件（避免阻塞主线程 & 10s 超时）
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    deliverDirect(context, valuesJson, ts, mid);
                } catch (Throwable e) {
                    log(context, "直投", "投递异常: " + safe(e));
                } finally {
                    try { pending.finish(); } catch (Throwable ignore) {}
                }
            }
        }, "pr-direct-deliver").start();
    }

    /** 直接投递：解析 → 写本地缓存 → su 写共享区 payload+trigger → 拉起 hook。全程不经 Service。 */
    private void deliverDirect(Context context, String valuesJson, long ts, String mid) {
        String payload = parseValues(valuesJson, ts, mid);
        if (payload == null) {
            log(context, "直投", "payload 解析失败, 放弃投递");
            return;
        }
        boolean complete = isCompletePayload(payload);
        try {
            // 1) 我方私有目录：LOCAL_PAYLOAD + last_complete（完整数据才更新，供手动同步用）
            writeLocal(LOCAL_PAYLOAD, payload);
            if (complete) {
                writeLocal(LAST_COMPLETE, payload);
                log(context, "缓存", "已更新完整数据缓存 last_complete.txt");
            }

            // 2) su 写小米健康共享目录：payload + trigger（含 chmod，跨命名空间可见）
            String cmd = "mkdir -p '" + DIR + "'; chmod 777 '" + DIR + "'; "
                    + "cp '" + LOCAL_PAYLOAD + "' '" + PAYLOAD + "'; chmod 666 '" + PAYLOAD + "'; "
                    + "printf 'auto|%d|pr' " + ts + " > '" + TRIGGER + "'; "
                    + "chmod 666 '" + TRIGGER + "'";
            int rc = su(cmd);
            log(context, "直投", "写 payload+trigger 返回=" + rc + " date=" + ts + " 完整=" + complete);
            if (rc != 0) {
                log(context, "直投", "写共享区失败(root?), 数据未投递");
                return;
            }
        } catch (Throwable e) {
            log(context, "直投", "投递异常: " + safe(e));
            return;
        }
        // 3) 确保小米健康 hook 可工作（root 拉起，不受后台启动服务限制）
        ensureMiHealthRunning(context);
    }

    /** 解析 PR values_json(JSONObject) → 引擎 payload(key=value)。muscle(kg) 映射为 lbm。 */
    private String parseValues(String json, long date, String mid) {
        try {
            JSONObject o = new JSONObject(json);
            StringBuilder sb = new StringBuilder();
            sb.append("date=").append(date).append('\n');
            sb.append("id=0\n");
            sb.append("from=com.example.dianzicheng\n");
            put(sb, "weight", num(o, "builtin.weight"));
            put(sb, "fat", num(o, "builtin.body_fat"));
            put(sb, "water", num(o, "builtin.water"));
            put(sb, "protein", num(o, "builtin.protein"));
            put(sb, "bone", num(o, "builtin.bone"));
            put(sb, "bmi", num(o, "builtin.bmi"));
            put(sb, "impedance", num(o, "builtin.impedance"));
            // PR 的 muscle 是 kg；引擎把 lbm 直接当肌肉公斤，避免当百分比再乘体重
            Double muscleKg = num(o, "builtin.muscle");
            if (muscleKg == null) muscleKg = num(o, "builtin.lbm");
            put(sb, "muscleKg", muscleKg);
            Double weight = num(o, "builtin.weight");
            if (weight == null || weight < 20 || weight > 400) {
                log(null, "解析", "体重无效: " + weight);
                return null;
            }
            return sb.toString();
        } catch (Throwable e) {
            log(null, "解析", "JSON 解析异常: " + safe(e));
            return null;
        }
    }

    private static Double num(JSONObject o, String key) {
        if (!o.has(key)) return null;
        try {
            double v = o.optDouble(key, Double.NaN);
            return Double.isNaN(v) ? null : v;
        } catch (Throwable ignore) { return null; }
    }

    private static void put(StringBuilder sb, String k, Double v) {
        if (v != null) sb.append(k).append('=').append(v).append('\n');
    }

    private static boolean isCompletePayload(String payload) {
        if (payload == null) return false;
        String[] lines = payload.split("\n");
        String[] keys = {"impedance", "fat", "muscleKg", "water", "bone", "protein", "bmi"};
        for (String line : lines) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String k = line.substring(0, eq).trim();
            for (String want : keys) {
                if (want.equals(k)) {
                    try { if (Double.parseDouble(line.substring(eq + 1).trim()) > 0) return true; }
                    catch (Throwable ignore) {}
                }
            }
        }
        return false;
    }

    private static void writeLocal(String path, String content) throws Exception {
        File f = new File(path);
        File p = f.getParentFile();
        if (p != null && !p.exists()) p.mkdirs();
        FileOutputStream fos = new FileOutputStream(f, false);
        try { fos.write(content.getBytes("UTF-8")); } finally { fos.close(); }
    }

    /** 确保小米健康 hook 可工作：主进程活着就静默；没运行就 root 拉起。 */
    private void ensureMiHealthRunning(Context context) {
        try {
            String pid = suOutput("pidof com.mi.health");
            if (pid != null && pid.trim().length() > 0) {
                log(context, "拉起", "小米健康主进程已运行, 后台静默同步, 不跳转");
                return;
            }
            log(context, "拉起", "小米健康未运行, root 拉起以激活 hook");
            int rc = su("monkey -p com.mi.health -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1");
            log(context, "拉起", "拉起命令返回=" + rc);
        } catch (Throwable e) {
            log(context, "拉起", "检测/拉起异常: " + safe(e));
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

    private static String suOutput(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", cmd});
            java.io.InputStream is = p.getInputStream();
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            p.getErrorStream().close();
            p.waitFor();
            return bos.toString("UTF-8");
        } catch (Throwable e) { return null; }
    }

    /** 日志：私有目录兜底 + Download(openscale_sync.log)。v30：受日志开关控制，默认关。 */
    private static void log(Context context, String tag, String msg) {
        try { if (!new File("/data/data/com.health.openscale.sync/files/log_enabled").exists()) return; }
        catch (Throwable ignore) { return; }
        String line = DateFormat.getDateTimeInstance().format(new Date())
                + " [" + tag + "] " + msg + "\n";
        Log.i(TAG, line.trim());
        try {
            File f = new File("/data/data/com.health.openscale.sync/files/openscale_sync_local.log");
            File p = f.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            FileOutputStream fos = new FileOutputStream(f, true);
            try { fos.write(line.getBytes("UTF-8")); } finally { fos.close(); }
        } catch (Throwable ignore) {}
        if (context == null) return;
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, "openscale_sync.log");
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS);
            Uri uri = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                String[] proj = { MediaStore.MediaColumns._ID };
                android.database.Cursor cur = context.getContentResolver().query(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, proj,
                        MediaStore.MediaColumns.DISPLAY_NAME + "=?",
                        new String[]{"openscale_sync.log"}, null);
                if (cur != null) {
                    try {
                        if (cur.moveToFirst()) {
                            long id = cur.getLong(cur.getColumnIndexOrThrow(MediaStore.MediaColumns._ID));
                            uri = Uri.withAppendedPath(MediaStore.Downloads.EXTERNAL_CONTENT_URI, Long.toString(id));
                        }
                    } finally { cur.close(); }
                }
                if (uri == null) uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            } else {
                File f = new File(android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS), "openscale_sync.log");
                uri = Uri.fromFile(f);
            }
            if (uri == null) return;
            java.io.OutputStream os = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    ? context.getContentResolver().openOutputStream(uri, "wa")
                    : context.getContentResolver().openOutputStream(uri);
            if (os != null) {
                try { os.write(line.getBytes("UTF-8")); } finally { os.close(); }
            }
        } catch (Throwable ignore) {}
    }

    private static String safe(Throwable e) {
        String m = e.getMessage();
        return (m == null || m.length() == 0) ? e.getClass().getSimpleName() : m;
    }
}
