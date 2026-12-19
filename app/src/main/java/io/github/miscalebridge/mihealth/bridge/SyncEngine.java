package io.github.miscalebridge.mihealth.bridge;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import io.github.miscalebridge.mihealth.BodyMetrics;
import io.github.miscalebridge.mihealth.BodyProfile;
import io.github.miscalebridge.mihealth.MiFitnessWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 体脂自动同步引擎 v27：运行在小米运动健康（com.mi.health）主进程内。
 *
 * v27 相对 v23~v26 的变化（收到即写）：
 *  - 上游 miuix 已在发送端保证「两段式测重第二段完成（或超时）后才对外广播一条完整数据」，
 *    因此接收端不再需要 v23 的 12s 合并窗口（纯体重暂存等待完整数据）。
 *  - v27 去掉合并窗口：收到 trigger 且 payload 有效，直接 doSync 写入小米健康。
 *  - 去重仍按 date(epoch ms)，避免同一次称重重复写入。
 *
 * 数据源：openScale 官方协议推送 / PR 广播，由 SyncService 投递的 payload.txt(key=value)，
 * 去重按 date，写入小米健康走 MiFitnessWriter（必须在 com.mi.health 进程反射私有 API）。
 */
public final class SyncEngine {
    private static final String DIR = "/data/data/com.mi.health/files/openscale_bridge";
    private static final String TRIGGER = DIR + "/trigger";
    private static final String PAYLOAD = DIR + "/payload.txt";
    private static final String SYNCED = DIR + "/synced_ids.txt";
    private static final String STATUS = DIR + "/status.txt";

    private static Context ctx;
    private static ClassLoader cl;
    private static Handler main;
    private static boolean running = false;
    private static boolean inited = false;
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    private SyncEngine() {}

    public static void init(Context c, ClassLoader loader) {
        if (inited) { LogUtil.log("引擎", "已初始化, 忽略重复 init"); return; }
        inited = true;
        ctx = c.getApplicationContext();
        if (ctx == null) ctx = c;
        LogUtil.setContext(ctx);
        cl = loader;
        main = new Handler(Looper.getMainLooper());
        LogUtil.log("引擎", "===== 体脂自动同步引擎 v27 初始化成功, 轮询线程已启动(收到即写) =====");
        startLoop();
    }

    private static void setStatus(String state, String detail) {
        String text = state + "|" + (detail == null ? "" : detail) + "|" + System.currentTimeMillis();
        FileOutputStream fos = null;
        try {
            File f = new File(STATUS);
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            fos = new FileOutputStream(f, false);
            fos.write(text.getBytes("UTF-8"));
        } catch (Throwable ignore) {
        } finally {
            if (fos != null) try { fos.close(); } catch (Throwable ignore) {}
        }
        LogUtil.log("状态", state + (detail == null ? "" : " " + detail));
    }

    private static void startLoop() {
        main.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (!running) {
                        String trig = readSmall(TRIGGER);
                        if (trig != null && trig.trim().length() > 0) {
                            String t = trig.trim();
                            LogUtil.log("引擎", "检测到触发标记: " + t);
                            new File(TRIGGER).delete();
                            final String payload = readAll(PAYLOAD);
                            if (payload != null && payload.trim().length() > 0) {
                                // v27: 收到即写，不再合并等待
                                EXEC.execute(new Runnable() {
                                    @Override public void run() {
                                        try { doSync(payload); }
                                        catch (Throwable e) {
                                            LogUtil.log("引擎", "同步线程异常: " + safe(e));
                                            setStatus("失败", "同步失败：" + safe(e));
                                            result("同步失败：" + safe(e));
                                        }
                                    }
                                });
                            }
                        }
                    }
                } catch (Throwable ignore) {}
                startLoop();
            }
        }, 1200);
    }

    private static void doSync(String payload) {
        if (payload == null || payload.trim().length() == 0) {
            setStatus("失败", "同步失败：未收到数据");
            result("同步失败：未收到数据");
            return;
        }
        Map<String, String> kv = parseKV(payload);
        String sDate = kv.get("date");
        long date = 0;
        try { date = Long.parseLong(sDate); } catch (Throwable ignore) {}
        double weight = parseD(kv.get("weight"), 0);
        if (date <= 0 || weight < 20 || weight > 400) {
            setStatus("失败", "同步失败：数据无效");
            result("同步失败：数据无效");
            return;
        }

        Set<Long> synced = readSynced();
        if (synced.contains(date)) {
            LogUtil.log("去重", "date=" + date + " 已同步过, 跳过");
            setStatus("无新数据", "没有新数据需要同步");
            result("没有新数据需要同步");
            return;
        }

        setStatus("同步中", "正在写入小米健康");
        double fat = parseD(kv.get("fat"), 0);
        double water = parseD(kv.get("water"), 0);
        double protein = parseD(kv.get("protein"), 0);
        double bone = parseD(kv.get("bone"), 0);
        double bmi = parseD(kv.get("bmi"), 0);
        double visceral = parseD(kv.get("visceral"), 0);
        double bmr = parseD(kv.get("bmr"), 0);
        double impedance = parseD(kv.get("impedance"), 0);
        double muscleKg = parseD(kv.get("muscleKg"), 0);

        Integer imp = impedance > 0 ? Integer.valueOf((int) Math.round(impedance)) : null;
        BodyMetrics m = new BodyMetrics(
                weight,
                imp,
                bmi > 0 ? Double.valueOf(bmi) : null,
                fat > 0 ? Double.valueOf(fat) : null,
                muscleKg > 0 ? Double.valueOf(muscleKg) : null,
                water > 0 ? Double.valueOf(water) : null,
                bone > 0 ? Double.valueOf(bone) : null,
                protein > 0 ? Double.valueOf(protein) : null,
                visceral > 0 ? Double.valueOf(visceral) : null,
                bmr > 0 ? Double.valueOf(bmr) : null,
                date);
        BodyProfile profile = null;
        try { profile = MiFitnessWriter.INSTANCE.resolveProfile(cl); }
        catch (Throwable e) { LogUtil.log("写入", "读取小米健康资料失败, profile=null: " + safe(e)); }

        LogUtil.log("写入", "date=" + date + " 体重=" + fmt(weight) + " 体脂=" + fmt(fat)
                + " 肌肉=" + fmt(muscleKg) + " 阻抗=" + (imp == null ? "无" : imp)
                + " profile=" + (profile == null ? "null" : "有"));

        final long finalDate = date;
        final double finalWeight = weight;
        final double finalFat = fat;
        final boolean[] done = {false};
        try {
            MiFitnessWriter.INSTANCE.write(cl, m, profile,
                    new kotlin.jvm.functions.Function2<Boolean, String, Object>() {
                        @Override public Object invoke(Boolean ok, String msg) {
                            if (done[0]) return null;
                            done[0] = true;
                            LogUtil.log("回调", "date=" + finalDate + " 结果=" + ok + " msg=" + msg);
                            if (ok != null && ok.booleanValue()) {
                                appendSynced(finalDate);
                                String out = "已同步 1 条，" + fmt(finalWeight) + "kg 体脂 " + fmt(finalFat) + "%";
                                setStatus("成功", out);
                                result(out);
                            } else {
                                setStatus("失败", "同步失败：写入失败");
                                result("同步失败：写入失败");
                            }
                            return null;
                        }
                    });
        } catch (Throwable e) {
            done[0] = true;
            LogUtil.log("写入", "write() 抛异常: " + safe(e));
            setStatus("失败", "同步失败：" + safe(e));
            result("同步失败：" + safe(e));
            return;
        }
        main.postDelayed(new Runnable() {
            @Override public void run() {
                if (!done[0]) {
                    done[0] = true;
                    LogUtil.log("回调", "1.5s 内无回调(超时跳过)");
                    setStatus("失败", "同步失败：写入超时");
                    result("同步失败：写入超时");
                }
            }
        }, 1500);
    }

    // ---------- 文件读写 ----------
    private static Map<String, String> parseKV(String text) {
        Map<String, String> m = new HashMap<String, String>();
        String[] lines = text.split("\n");
        for (String line : lines) {
            int i = line.indexOf('=');
            if (i > 0) m.put(line.substring(0, i).trim(), line.substring(i + 1).trim());
        }
        return m;
    }

    private static double parseD(String s, int def) {
        try { return Double.parseDouble(s); } catch (Throwable ignore) { return def; }
    }

    private static String readSmall(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[512];
            int n = fis.read(buf);
            fis.close();
            return n > 0 ? new String(buf, 0, n, "UTF-8") : "";
        } catch (Throwable e) { return null; }
    }

    private static String readAll(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) return null;
            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[4096];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = fis.read(buf)) != -1) sb.append(new String(buf, 0, n, "UTF-8"));
            fis.close();
            return sb.toString();
        } catch (Throwable e) { return null; }
    }

    private static Set<Long> readSynced() {
        Set<Long> s = new HashSet<Long>();
        String out = readAll(SYNCED);
        if (out != null) {
            String[] lines = out.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.length() > 0) {
                    try { s.add(Long.valueOf(Long.parseLong(line))); } catch (Throwable ignore) {}
                }
            }
        }
        return s;
    }

    private static void appendSynced(long ts) {
        try {
            FileOutputStream fos = new FileOutputStream(SYNCED, true);
            fos.write((ts + "\n").getBytes("UTF-8"));
            fos.close();
        } catch (Throwable ignore) {}
    }

    private static String fmt(double d) { return String.format(Locale.US, "%.1f", d); }
    private static String safe(Throwable e) {
        String m = e.getMessage();
        return (m == null || m.length() == 0) ? e.getClass().getSimpleName() : m;
    }

    /**
     * v27 结果反馈：仅 Toast（已取消横幅/状态栏通知）。
     * Toast 为前台可见提示；后台被系统拦截不影响写入，结果仍写入 status.txt 与 Download 日志。
     */
    private static void result(final String msg) {
        LogUtil.log("反馈", "结果: " + msg);
        if (main == null || ctx == null) return;
        main.post(new Runnable() {
            @Override public void run() {
                try { Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show(); }
                catch (Throwable ignore) {}
            }
        });
    }
}
