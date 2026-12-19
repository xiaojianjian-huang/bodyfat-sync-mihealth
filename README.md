# 体脂自动同步至小米健康（bodyfat-sync-mihealth）

一个 **LSPosed / Xposed 模块**，把体脂秤的一次称重结果（体重 + 体成分）**自动写入小米运动健康（小米健康）**。以独立 App 形式安装，包名 `com.health.openscale.sync`，与体脂秤 App 本体完全解耦、互不影响。

> 目标：让不支持直接写入小米健康、或官方生态封闭的体脂秤，也能把完整体成分沉淀到小米健康，无需手动录入。

## 特性

- **双数据源，同时支持**
  1. **openScale 官方同步协议**（推荐）：openScale 正式版保存测量后，用官方约定主动推送 JSON，稳定、不怕 App 升级。
  2. **体脂秤 App 对外广播**：接收 `MEASUREMENT_SYNC` 广播（见[协议约定](docs/广播协议.md)），适配本项目 fork 的 Miuix 体脂秤 App 等可通过广播对外发数的秤。
- **完整体成分**：体重、体脂率、肌肉量、水分、骨量、蛋白质、BMI、内脏脂肪、基础代谢、阻抗（取决于数据源提供了哪些）。
- **两段式保存适配**：只认「身体成分确定后」的完整体重记录，避免把 `阻抗=0` 的中间态写进小米健康。
- **收到即写 + 幂等去重**：按称重时间戳去重，同一次称重只写一条，重复推送不重复写入。
- **后台稳定**：开机自启 + 常驻静默前台服务 + 组件直投，尽量对抗国产 ROM（MIUI 等）的后台清理。
- **一键手动同步**：点桌面图标或页面按钮，检查并同步最近一条完整数据。
- **调试日志默认关闭**：需要排查时再打开，避免日志堆积。

## 演示界面

安装后桌面图标即模块入口，界面为简体中文，包含：数据源说明、自动/手动同步说明、后台保活提示、LSPosed 作用域配置说明、日志开关与「立即同步最近一条」按钮。

## 快速开始

1. 安装 [LSPosed](https://github.com/LSPosed/LSPosed)（或 Xposed 框架），激活模块。
2. 安装本仓库 `apk/` 下的 `bodyfat-sync-mihealth-v30-debug.apk`。
3. 在 LSPosed 中启用本模块，**作用域只勾选「小米运动健康 com.mi.health」**。
4. 重启一次手机（让 hook 注入与开机自启生效）。
5. **打开一次本模块 App**（触发保活服务与手动同步检查），并在系统设置里给本 App 开启：自启动、后台运行、电池不优化、加入后台白名单。
6. 用体脂秤正常称重即可自动同步；如需核对，点模块图标手动同步。

> 详细配置与常见问题见 [使用与配置](docs/使用与配置.md) 与 [v30 保活与日志开关说明](docs/v30-保活与日志开关说明.md)。

## 技术实现方式

整体是一条「**数据投递 → 跨进程桥接 → hook 写入小米健康**」的链路，分为跑在**模块 App 进程**和跑在**小米健康进程**两部分。

### 1. 数据入口：两种数据源统一成同一份 payload

不管数据来自哪里，最终都会被归一化成一份 `key=value` 文本 payload（`date / weight / fat / water / protein / bone / bmi / visceral / bmr / impedance / muscleKg`），再走同一条写入链路。

- **openScale 官方协议**：openScale 保存测量后显式启动 `com.health.openscale.sync.core.service.SyncService`，通过 extras 传入 `mode / id / userId / date / values(JSON 数组) / package`。服务解析 `values` 里 `builtin.*` identity（如 `builtin.weight`、`builtin.body_fat`）为 payload。（[源码](app/src/main/java/com/health/openscale/sync/core/service/SyncService.java)）
- **广播协议**：`MeasurementSyncReceiver` 接收显式广播 `com.example.dianzicheng.action.MEASUREMENT_SYNC`，解析 `values_json` 为 payload。广播由系统直接唤醒，规避了 Android 12+ 对「后台启动前台服务」的限制——这是保证「退到后台后仍能同步」的关键。（[源码](app/src/main/java/com/health/openscale/sync/core/service/MeasurementSyncReceiver.java)、[协议约定](docs/广播协议.md)）

### 2. 跨进程桥接：共享目录文件 + trigger 轮询

模块 App 进程**不直接调用小米健康私有 API**（跨进程且无公开接口），而是：

1. 通过 `su -M` 把归一化后的 `payload.txt` 写到小米健康的私有目录 `/data/data/com.mi.health/files/openscale_bridge/`，并写一个 `trigger` 触发标记文件（`su -M` 保证跨命名空间可见，附 `chmod` 保证 hook 进程可读）。
2. 检测小米健康主进程是否运行：在跑则后台静默等待；不在跑则 root 拉起以激活 hook，**全程不跳转界面**。

### 3. 写入端：hook 小米健康主进程，反射私有 API

模块入口 `HookEntry` 实现 `IXposedHookLoadPackage`，只在 `com.mi.health` 主进程 hook `Application.attach`，注入 `SyncEngine`（[源码](app/src/main/java/io/github/miscalebridge/mihealth/hook/HookEntry.java)）。

`SyncEngine` 在小米健康进程内起一个低打扰轮询线程（约 1.2s 间隔），检测到 `trigger` 就读取 payload：

- 用 `date` 去重（读 `synced_ids.txt`）；
- 组出 `BodyMetrics`（体重/阻抗/体脂/肌肉/水分/骨量/蛋白/内脏脂肪/基础代谢）；
- 反射小米健康的 `resolveProfile` 读取用户画像，调用其写库私有 API 落库，回调成功后把 `date` 记入去重表；
- 结果通过 Toast + `status.txt` 反馈（1.5s 无回调按超时处理）。

因为写入发生在小米健康**自己的进程、用它的 ClassLoader 反射它自己的私有 API**，所以数据直接进入小米健康数据库，外观与非 hook 用户一致。（[源码](app/src/main/java/io/github/miscalebridge/mihealth/bridge/SyncEngine.java)）

### 4. 稳定性设计（v30）

- `BootReceiver` 监听开机/解锁/本包升级，拉起保活服务；
- `KeepAliveService` 为静默前台服务（`IMPORTANCE_MIN`），`START_STICKY`，进程被回收后自动重建；
- 静态 `MeasurementSyncReceiver` 在 `goAsync()` 的子线程内完成「解析→写共享区→拉起 hook」，不经 Service，规避后台启动限制。
- 日志开关 `log_enabled` 默认关闭，打开后写 `Download/openscale_sync.log` 与 `Download/mihealth_hook_openscale.log`。

### 权限与前提

- **需要 root**（提供 `su`，用于跨应用写共享目录与拉起小米健康）。
- **需要 LSPosed/Xposed**（用于 hook 小米健康写入）。
- Android 8.0（API 26）+；targetSdk 33，compileSdk 34。

## 主要支持的秤 / 数据源范围

本模块是**数据接收与写入端**，本身不直连体脂秤，因此「支持哪些秤」取决于上游数据入口：

| 数据入口 | 支持的秤范围 | 体成分完整度 |
|---|---|---|
| **openScale 官方同步协议** | **openScale 支持的全部机型（约 130+ 款）**，见 [openScale 官方支持机型列表](https://github.com/oliexdev/openScale/wiki/Supported-scales-in-openScale)，本地备份见 [docs/openScale-支持机型列表.md](docs/openScale-支持机型列表.md) | 取决于机型：支持体脂的机型给出完整体成分；仅体重的机型只同步体重 |
| **对外广播协议** | 任何按[广播协议](docs/广播协议.md)主动发数的体脂秤 App（如本项目 fork 的 Miuix 体脂秤 App，含 AFU A1 / AM-D6 / C0 广播秤等适配） | 取决于广播里 `values_json` 是否带体成分字段；模块按「身体成分确定后」的完整数据投递 |

**实测跑通的组合**（真实设备验证）：

- openScale 正式版（含 AFU A1 支持分支）→ 本模块 → 小米运动健康；
- Miuix 体脂秤 App（两段式保存，第二段完成后广播完整数据）→ 本模块 → 小米运动健康。

> 说明：本模块**不保证**所有机型的所有字段都能写入小米健康——这正是上游数据源能提供什么就写什么。若某秤在 openScale / 体脂秤 App 里能显示完整体成分，本模块就能同步完整体成分。

## 快速验证

1. 打开模块 App，确认 LSPosed 作用域勾选了小米健康。
2. 需要排查时打开「调试日志」开关。
3. 称重，等 10~15 秒，查看小米健康是否新增记录。
4. 点模块图标「立即同步最近一条」，根据 Toast 判断结果。

## 目录结构

```
app/src/main/java/            核心 Java 源码（服务、接收器、hook、引擎、UI）
app/stubs/                    编译用桩（Xposed API / 小米健康反射类签名）
app/src/main/AndroidManifest.xml
app/src/main/assets/xposed_init
app/src/main/res/values/      应用名与作用域
apk/                          已签名 v30 debug APK
docs/                         中文文档
scripts/build.sh              从源码重建 APK 的脚本
```

## 从源码构建

```bash
# 需要：JDK、Android SDK build-tools（d8/zipalign/apksigner）、apktool、baksmali/smali
bash scripts/build.sh
```

脚本以本仓库内置的编译产物为基准做增量替换；完整手工步骤见 [构建说明](docs/构建与调试.md)。

## 协议约定

见 [docs/广播协议.md](docs/广播协议.md)：action、extras、`values_json` 的 `builtin.*` identity、单位口径、两段式触发时机、幂等去重。

## 致谢与声明

- openScale 官方同步协议参考：[oliexdev/openScale](https://github.com/oliexdev/openScale)、[oliexdev/openScale-sync](https://github.com/oliexdev/openScale-sync)。
- 本项目为个人学习与自用目的，非官方、无担保。使用 hook 与 root 有一定风险，请自行评估。数据仅在本地设备流转，不上传第三方。
- 小米运动健康、openScale 等商标归各自所有者所有。
