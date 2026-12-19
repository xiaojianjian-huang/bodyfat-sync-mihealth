package io.github.miscalebridge.mihealth.bridge;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.util.Date;

/**
 * 排查日志（v11：日志不再依赖 root / su -M / 15 秒等待）。
 *
 * 旧版（v10）把日志写进应用私有目录，再由桌面后台的 su -M 脚本在等待同步完成后
 * 汇总导出到 Download。只要 su -M 在这台设备上失败、脚本被中断、或 done 标记没来，
 * 日志就一个字都出不来——越是需要排障越看不到日志。
 *
 * v11 改为双通道，两条都与 root 无关：
 *   1) 公共 Download（主通道）：用 MediaStore 直接写 /sdcard/Download/mihealth_sync.log，
 *      普通权限即可，桌面进程和 hook 进程都能写，实时可见。
 *   2) 应用私有目录（兜底）：两个进程各写各的 files/，100% 可写。
 * 任何一条成功即可；两条都失败才真的没日志（几乎不可能）。
 */
public final class LogUtil {
    // v18 auto 版：日志文件名统一带 _auto，避免与共存的 v17 写同一份 Download 日志。
    private static final String SUFFIX = "_openscale";
    private static final String HOOK_LOG = "/data/data/com.mi.health/files/mihealth_hook" + SUFFIX + ".log";
    private static final String DESKTOP_LOG = "/data/data/com.health.openscale.sync/files/mihealth_sync" + SUFFIX + ".log";

    private static Context appCtx;
    private static Uri downloadUri;
    private static boolean downloadTried = false;
    private static boolean downloadOk = false;

    // v30：日志总开关。默认关闭（开关文件不存在），需要排查时在模块页面打开。
    // 桌面进程(com.health.openscale.sync)与 hook 进程(com.mi.health)各读自己目录下的开关文件，
    // 由页面 toggle 时同步写入/删除。进程内缓存路径（包名不变），但每次都查文件存在性，开关即时生效。
    private static String logSwitchPath = null;
    private static String getSwitchPath() {
        if (logSwitchPath == null) {
            String pkg = "";
            try { pkg = (appCtx == null) ? "" : String.valueOf(appCtx.getPackageName()); } catch (Throwable ignore) {}
            logSwitchPath = "com.mi.health".equals(pkg)
                    ? "/data/data/com.mi.health/files/openscale_bridge/log_enabled"
                    : "/data/data/com.health.openscale.sync/files/log_enabled";
        }
        return logSwitchPath;
    }

    private LogUtil() {}

    /** 三个入口（桌面 Activity / hook / 引擎）都调用，注入一个可用 Context。 */
    public static void setContext(Context c) {
        if (c != null) appCtx = c.getApplicationContext();
    }

    public static void log(String tag, String msg) {
        // v30：日志开关默认关闭，只有开关文件存在时才写任何日志（含 Download + 私有兜底）
        try { if (!new File(getSwitchPath()).exists()) return; } catch (Throwable ignore) { return; }
        try {
            String s = (msg == null) ? "" : msg;
            s = s.replace("\n", " ").replace("\r", " ").replace("'", "`");
            String line = DateFormat.getDateTimeInstance().format(new Date())
                    + " [" + tag + "] " + s + "\n";
            // 主通道：公共 Download（MediaStore，零 root，实时可见）
            appendDownload(line);
            // 兜底：私有目录（旧通道，保留）
            append(HOOK_LOG, line);
            append(DESKTOP_LOG, line);
        } catch (Throwable ignore) {}
    }

    /** 标记一次新会话：追加分隔线，绝不清空。 */
    public static void clear() {
        log("会话", "========== 新会话 " +
                DateFormat.getDateTimeInstance().format(new Date()) + " ==========");
    }

    /** 桌面入口写 mihealth_sync.log，hook(xiaomi健康进程)写 mihealth_hook.log，互不冲突。 */
    private static String displayName(Context c) {
        String pkg = "";
        try { pkg = (c == null) ? "" : String.valueOf(c.getPackageName()); } catch (Throwable ignore) {}
        if ("com.mi.health".equals(pkg)) return "mihealth_hook" + SUFFIX + ".log";
        return "mihealth_sync" + SUFFIX + ".log";
    }

    /** 用 MediaStore 追加到公共 Download 的日志文件。 */
    private static void appendDownload(String line) {
        Context c = appCtx;
        if (c == null) return;
        try {
            Uri uri = resolveDownloadUri(c);
            if (uri == null) return;
            OutputStream os = null;
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    os = c.getContentResolver().openOutputStream(uri, "wa"); // append
                } else {
                    os = c.getContentResolver().openOutputStream(uri); // 覆盖式，旧机兜底
                }
                if (os != null) os.write(line.getBytes("UTF-8"));
            } finally {
                if (os != null) try { os.close(); } catch (Throwable ignore) {}
            }
        } catch (Throwable t) {
            downloadOk = false;
            downloadTried = false; // 下次重试
        }
    }

    /** 找到（或首次创建）Download 里的日志文件 URI，缓存在静态字段。 */
    private static Uri resolveDownloadUri(Context c) {
        if (downloadOk && downloadUri != null) return downloadUri;
        if (downloadTried && downloadUri == null) return null;
        downloadTried = true;
        final String displayName = displayName(c);
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                String[] proj = { MediaStore.MediaColumns._ID };
                String sel = MediaStore.MediaColumns.DISPLAY_NAME + "=?";
                android.database.Cursor cur = c.getContentResolver().query(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, proj, sel,
                        new String[]{ displayName }, null);
                if (cur != null) {
                    try {
                        if (cur.moveToFirst()) {
                            long id = cur.getLong(cur.getColumnIndexOrThrow(MediaStore.MediaColumns._ID));
                            downloadUri = Uri.withAppendedPath(
                                    MediaStore.Downloads.EXTERNAL_CONTENT_URI, Long.toString(id));
                        }
                    } finally { cur.close(); }
                }
                if (downloadUri == null) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                            android.os.Environment.DIRECTORY_DOWNLOADS);
                    downloadUri = c.getContentResolver().insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                }
            } else {
                File f = new File(android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS), displayName);
                File parent = f.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                downloadUri = Uri.fromFile(f);
            }
            downloadOk = (downloadUri != null);
        } catch (Throwable t) {
            downloadUri = null;
            downloadOk = false;
        }
        return downloadUri;
    }

    private static void append(String path, String line) {
        FileOutputStream fos = null;
        try {
            File f = new File(path);
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            fos = new FileOutputStream(f, true);
            fos.write(line.getBytes("UTF-8"));
        } catch (Throwable ignore) {
        } finally {
            if (fos != null) try { fos.close(); } catch (Throwable ignore) {}
        }
    }
}
