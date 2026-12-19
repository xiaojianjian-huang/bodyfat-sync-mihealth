package com.health.openscale.sync.core.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.Date;

/**
 * 体脂自动同步至小米健康（v24）数据接收服务。
 *
 * 支持两种数据源：
 *   1) openScale 官方同步协议：显式组件启动本服务，extras(mode/id/userId/date/values/package)；
 *   2) 电子秤 App（PR 广播）：MeasurementSyncReceiver 转成官方协议后同样投递到本服务。
 *
 * 本服务运行在「我方 App 进程」，负责：
 *   1) 解析数据 → payload；
 *   2) su -M 写 payload+trigger 到小米健康私有共享目录；
 *   3) 检测小米健康主进程：活着则后台静默同步（不跳转），未运行则 root 拉起以激活 hook；
 *   4) manual 模式：重发最近一条缓存数据（点桌面图标触发）。
 *
 * 真正写入小米健康仍由运行在 com.mi.health 进程的 SyncEngine 反射私有 API 完成。
 */
public class SyncService extends Service {
    private static final String TAG = "BodyFatSyncSvc";

    private static final String DIR = "/data/data/com.mi.health/files/openscale_bridge";
    private static final String TRIGGER = DIR + "/trigger";
    private static final String PAYLOAD = DIR + "/payload.txt";
    private static final String SYNCED = DIR + "/synced_ids.txt";
    private static final String LOCAL_PAYLOAD = "/data/data/com.health.openscale.sync/files/payload.txt";
    /** v25：最近一次「完整数据」缓存（含体成分），手动同步只读它，绝不重投纯体重。 */
    private static final String LAST_COMPLETE = "/data/data/com.health.openscale.sync/files/last_complete.txt";
    /** v26：手动同步结果文件，供 MainActivity 前台读取后 Toast（规避后台 Toast 被拦截）。 */
    private static final String MANUAL_RESULT = "/data/data/com.health.openscale.sync/files/manual_result.txt";

    private static final int FG_ID = 2001;
    private static final String CHANNEL = "openscale_sync_service";

    @Override public void onCreate() {
        super.onCreate();
        startForegroundCompat();
        log("服务", "SyncService 创建, 前台服务已启动");
    }

    private void startForegroundCompat() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
                NotificationChannel ch = new NotificationChannel(CHANNEL,
                        "体脂自动同步服务", NotificationManager.IMPORTANCE_LOW);
                ch.setDescription("称重后自动同步到小米健康，可安全隐藏");
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    ? new Notification.Builder(this, CHANNEL)
                    : new Notification.Builder(this);
            b.setContentTitle("体脂同步服务运行中")
                    .setContentText("称重后自动同步至小米健康")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .setPriority(Notification.PRIORITY_LOW);
            startForeground(FG_ID, b.build());
        } catch (Throwable e) {
            Log.e(TAG, "startForeground 失败", e);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            handle(intent);
        } catch (Throwable e) {
            log("服务", "onStartCommand 异常: " + safe(e));
        }
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void handle(Intent i) {
        if (i == null) { log("服务", "intent 为空, 忽略"); return; }
        String mode = i.getStringExtra("mode");
        long date = i.getLongExtra("date", 0L);
        int id = i.getIntExtra("id", 0);
        int userId = i.getIntExtra("userId", 0);
        String values = i.getStringExtra("values");
        String fromPkg = i.getStringExtra("package");
        log("推送", "mode=" + mode + " id=" + id + " userId=" + userId
                + " date=" + date + " from=" + fromPkg
                + " valuesLen=" + (values == null ? 0 : values.length()));

        if ("insert".equals(mode) || "update".equals(mode)) {
            if (values == null || values.length() == 0) {
                log("推送", "values 为空, 无法写入");
                return;
            }
            String payload = parseValues(values, date, id, fromPkg);
            if (payload == null) { log("推送", "payload 解析失败"); return; }
            deliver(payload, date, mode);
        } else if ("manual".equals(mode)) {
            deliverManual();
        } else if ("delete".equals(mode)) {
            log("推送", "delete 事件(id=" + id + "): 小米健康侧暂不删除, 仅记录");
        } else if ("clear".equals(mode)) {
            log("推送", "clear 事件(userId=" + userId + "): 小米健康侧暂不清除, 仅记录");
        } else if ("changed".equals(mode)) {
            log("推送", "changed 批量事件: 依赖逐条 insert/update");
        } else {
            log("推送", "未知 mode=" + mode + ", 忽略");
        }
    }

    /**
     * 解析 values JSON（openScale 官方协议 / PR 广播转换后的统一格式）：
     *   [{"identity":"builtin.weight","unit":"kg","value":71.3}, ...]
     */
    private String parseValues(String json, long date, int id, String fromPkg) {
        try {
            JSONArray arr = new JSONArray(json);
            Double weight = null, fat = null, water = null, protein = null;
            Double bone = null, bmi = null, visceral = null, bmr = null, impedance = null;
            Double musclePct = null, lbm = null;

            for (int k = 0; k < arr.length(); k++) {
                JSONObject o = arr.getJSONObject(k);
                String identity = o.optString("identity", "");
                if (!o.has("value")) continue;
                double v = o.getDouble("value");
                String shortId = identity.contains(".") ? identity.substring(identity.lastIndexOf('.') + 1) : identity;
                if ("weight".equals(shortId)) weight = v;
                else if ("body_fat".equals(shortId)) fat = v;
                else if ("water".equals(shortId)) water = v;
                else if ("protein".equals(shortId)) protein = v;
                else if ("bone".equals(shortId)) bone = v;
                else if ("bmi".equals(shortId)) bmi = v;
                else if ("visceral_fat".equals(shortId)) visceral = v;
                else if ("bmr".equals(shortId)) bmr = v;
                else if ("impedance".equals(shortId)) impedance = v;
                else if ("muscle".equals(shortId)) musclePct = v;
                else if ("lbm".equals(shortId)) lbm = v;
            }

            if (weight == null || weight < 20 || weight > 400) {
                log("解析", "体重无效或缺失: " + weight);
                return null;
            }

            Double muscleKg = null;
            if (musclePct != null) muscleKg = round(weight * musclePct / 100.0, 3);
            else if (lbm != null) muscleKg = lbm;

            StringBuilder sb = new StringBuilder();
            sb.append("date=").append(date).append('\n');
            sb.append("id=").append(id).append('\n');
            sb.append("from=").append(fromPkg == null ? "" : fromPkg).append('\n');
            sb.append("weight=").append(weight).append('\n');
            put(sb, "fat", fat); put(sb, "water", water); put(sb, "protein", protein);
            put(sb, "bone", bone); put(sb, "bmi", bmi); put(sb, "visceral", visceral);
            put(sb, "bmr", bmr); put(sb, "impedance", impedance); put(sb, "muscleKg", muscleKg);
            log("解析", "weight=" + weight + " fat=" + fat + " muscleKg=" + muscleKg
                    + " water=" + water + " bone=" + bone + " bmi=" + bmi);
            return sb.toString();
        } catch (Throwable e) {
            log("解析", "JSON 解析异常: " + safe(e));
            return null;
        }
    }

    private static void put(StringBuilder sb, String k, Double v) {
        if (v != null) sb.append(k).append('=').append(v).append('\n');
    }
    private static double round(double v, int scale) {
        double p = Math.pow(10, scale);
        return Math.round(v * p) / p;
    }

    /** 自动投递：写 payload+trigger，并确保小米健康 hook 可工作。 */
    private void deliver(String payload, long date, String mode) {
        try {
            File local = new File(LOCAL_PAYLOAD);
            File parent = local.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            FileOutputStream fos = new FileOutputStream(local, false);
            fos.write(payload.getBytes("UTF-8"));
            fos.close();

            // v25：完整数据（带体成分）另存一份，供手动同步使用；纯体重不覆盖，避免手动同步重投纯体重。
            if (isCompletePayload(payload)) {
                File complete = new File(LAST_COMPLETE);
                File cp = complete.getParentFile();
                if (cp != null && !cp.exists()) cp.mkdirs();
                FileOutputStream cfos = new FileOutputStream(complete, false);
                cfos.write(payload.getBytes("UTF-8"));
                cfos.close();
                log("缓存", "已更新完整数据缓存 last_complete.txt");
            }

            String cmd = "mkdir -p '" + DIR + "'; chmod 777 '" + DIR + "'; "
                    + "cp '" + LOCAL_PAYLOAD + "' '" + PAYLOAD + "'; chmod 666 '" + PAYLOAD + "'; "
                    + "printf 'auto|%d|%s' " + date + " '" + mode + "' > '" + TRIGGER + "'; "
                    + "chmod 666 '" + TRIGGER + "'";
            int rc = su(cmd);
            log("投递", "su -M 写 payload+trigger 返回=" + rc + " date=" + date);
        } catch (Throwable e) {
            log("投递", "投递异常: " + safe(e));
            return;
        }
        ensureMiHealthRunning();
    }

    /**
     * v26 手动同步：触发一次「正常同步检查」，不再清去重、不再重投旧数据。
     *  - 只读最近完整数据（last_complete.txt），绝不重投纯体重；
     *  - 若该条已同步过 → 提示"已同步过"，不重复写入；
     *  - 若未同步 → 投递给引擎正常写入（保留去重，引擎写成功自然记入 synced）；
     *  - 所有分支都给 Toast 反馈。
     */
    private void deliverManual() {
        String payload = readLocal(LAST_COMPLETE);
        if (payload == null || payload.trim().length() == 0 || !isCompletePayload(payload)) {
            log("手动", "暂无完整体脂数据（请先完成一次含体成分的称重）");
            toast("暂无完整体脂数据，请先完成一次含体成分的称重");
            return;
        }
        long date = extractDate(payload);
        // 已同步过 → 直接提示，不重复写入（这正是用户期望的"提示已同步过"）
        if (isDateSynced(date)) {
            log("手动", "date=" + date + " 已同步过, 提示并不重复写入");
            toast("这条数据已同步过，无需重复同步");
            return;
        }
        try {
            File local = new File(LOCAL_PAYLOAD);
            File parent = local.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            FileOutputStream fos = new FileOutputStream(local, false);
            fos.write(payload.getBytes("UTF-8"));
            fos.close();

            // 注意：不清 synced_ids，让引擎正常去重；trigger 标注 manual 仅用于日志
            String cmd = "mkdir -p '" + DIR + "'; chmod 777 '" + DIR + "'; "
                    + "cp '" + LOCAL_PAYLOAD + "' '" + PAYLOAD + "'; chmod 666 '" + PAYLOAD + "'; "
                    + "printf 'manual|%d|manual' " + date + " > '" + TRIGGER + "'; "
                    + "chmod 666 '" + TRIGGER + "'";
            int rc = su(cmd);
            log("手动", "投递最近完整数据 date=" + date + " 返回=" + rc);
            if (rc != 0) {
                toast("手动同步投递失败，请检查 root 授权");
                return;
            }
        } catch (Throwable e) {
            log("手动", "手动投递异常: " + safe(e));
            toast("手动同步异常：" + safe(e));
            return;
        }
        ensureMiHealthRunning();
        toast("已触发手动同步，正在写入小米健康");
    }

    /** 读取共享区 synced_ids.txt，判断某 date 是否已同步。 */
    private static boolean isDateSynced(long date) {
        if (date <= 0) return false;
        try {
            String out = suOutput("cat '" + SYNCED + "' 2>/dev/null");
            if (out == null) return false;
            String[] lines = out.split("\n");
            for (String line : lines) {
                if (date == Long.parseLong(line.trim())) return true;
            }
        } catch (Throwable ignore) {}
        return false;
    }

    /** 写手动同步结果文件（MainActivity 前台读取后 Toast），并附带时间戳用于判新。 */
    private static void writeManualResult(String msg) {
        try {
            File f = new File(MANUAL_RESULT);
            File p = f.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            FileOutputStream fos = new FileOutputStream(f, false);
            fos.write((System.currentTimeMillis() + "\n" + msg).getBytes("UTF-8"));
            fos.close();
        } catch (Throwable ignore) {}
    }

    /** 主线程 Toast（我方进程前台可见）；同时写结果文件供页面兜底读取。 */
    private void toast(final String msg) {
        writeManualResult(msg);
        try {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    try { Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show(); }
                    catch (Throwable ignore) {}
                }
            });
        } catch (Throwable ignore) {}
    }

    /** payload 是否含体成分（与 SyncEngine.isComplete 口径一致）：任一派生指标 > 0。 */
    private static boolean isCompletePayload(String payload) {
        if (payload == null) return false;
        String[] lines = payload.split("\n");
        String[] keys = {"impedance", "fat", "muscleKg", "water", "bone", "protein", "bmi", "visceral", "bmr"};
        for (String line : lines) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String k = line.substring(0, eq).trim();
            for (String want : keys) {
                if (want.equals(k)) {
                    try {
                        if (Double.parseDouble(line.substring(eq + 1).trim()) > 0) return true;
                    } catch (Throwable ignore) {}
                }
            }
        }
        return false;
    }

    /**
     * 确保小米健康 hook 可工作：
     *   - 主进程活着 → 不动（SyncEngine 轮询线程在后台读 trigger，不跳转 App）；
     *   - 未运行 → root 拉起主 Activity 以触发 Application.attach 注入 hook。
     */
    private void ensureMiHealthRunning() {
        try {
            String pid = suOutput("pidof com.mi.health");
            if (pid != null && pid.trim().length() > 0) {
                log("拉起", "小米健康主进程已运行(pid=" + pid.trim().split(" ")[0] + "), 后台静默同步, 不跳转");
                return;
            }
            log("拉起", "小米健康未运行, root 拉起以激活 hook");
            int rc = su("monkey -p com.mi.health -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1");
            log("拉起", "拉起命令返回=" + rc);
        } catch (Throwable e) {
            log("拉起", "检测/拉起异常: " + safe(e));
        }
    }

    private static String readLocal(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[8192];
            int n = fis.read(buf);
            fis.close();
            return n > 0 ? new String(buf, 0, n, "UTF-8") : "";
        } catch (Throwable e) { return null; }
    }

    private static long extractDate(String payload) {
        String[] lines = payload.split("\n");
        for (String line : lines) {
            if (line.startsWith("date=")) {
                try { return Long.parseLong(line.substring(5).trim()); } catch (Throwable ignore) {}
            }
        }
        return 0L;
    }

    private static int su(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-M", "-c", cmd});
            java.io.InputStream is = p.getInputStream();
            byte[] buf = new byte[4096];
            while (is.read(buf) != -1) { /* drain */ }
            p.getErrorStream().close();
            return p.waitFor();
        } catch (Throwable e) {
            return -1;
        }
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
        } catch (Throwable e) {
            return null;
        }
    }

    private static String safe(Throwable e) {
        String m = e.getMessage();
        return (m == null || m.length() == 0) ? e.getClass().getSimpleName() : m;
    }

    /** 写公共 Download 日志（MediaStore，零 root，实时可见）+ 私有目录兜底。v30：受日志开关控制，默认关。 */
    private void log(String tag, String msg) {
        try { if (!new File("/data/data/com.health.openscale.sync/files/log_enabled").exists()) return; }
        catch (Throwable ignore) { return; }
        String line = DateFormat.getDateTimeInstance().format(new Date())
                + " [" + tag + "] " + msg + "\n";
        Log.i(TAG, line.trim());
        // 兜底：先写我方私有目录，零权限、100% 可写（MediaStore 失败时仍有日志）
        try {
            File f = new File("/data/data/com.health.openscale.sync/files/openscale_sync_local.log");
            File p = f.getParentFile();
            if (p != null && !p.exists()) p.mkdirs();
            FileOutputStream fos = new FileOutputStream(f, true);
            try { fos.write(line.getBytes("UTF-8")); } finally { fos.close(); }
        } catch (Throwable ignore) {}
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, "openscale_sync.log");
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS);
            Uri uri = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                String[] proj = { MediaStore.MediaColumns._ID };
                android.database.Cursor cur = getContentResolver().query(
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
                if (uri == null) uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            } else {
                File f = new File(android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS), "openscale_sync.log");
                uri = Uri.fromFile(f);
            }
            if (uri == null) return;
            java.io.OutputStream os = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    ? getContentResolver().openOutputStream(uri, "wa")
                    : getContentResolver().openOutputStream(uri);
            if (os != null) {
                try { os.write(line.getBytes("UTF-8")); } finally { os.close(); }
            }
        } catch (Throwable ignore) {}
    }
}
