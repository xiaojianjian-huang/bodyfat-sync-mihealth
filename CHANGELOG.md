# 更新日志

## v30（保活与日志开关）
- 新增开机自启（`BootReceiver`）+ 常驻静默前台服务（`KeepAliveService`），降低后台被清理导致广播收不到的概率。
- 调试日志改为默认关闭，模块页面新增开关；排查完可关，避免日志堆积。
- 广播接收器 `goAsync()` 线程直投，不经 Service，规避 Android 12+ 后台启动前台服务限制。

## v29（后台直投修复）
- `MeasurementSyncReceiver` 收到广播后直接完成「解析→写共享区→拉起 hook」，不再 `startForegroundService`，修复退后台后隔一会不同步的问题。

## v28（日志与 Toast 修复）
- 送达日志加私有目录兜底；Toast 统一只由一处弹，避免重复。

## v27（收到即写）
- 上游保证「身体成分确定后再广播」，接收端去掉 12s 合并窗口，收到 trigger 即写；保留按时间戳去重。

## v24~v26（手动同步与四项修复）
- 手动同步只读最近完整数据、不清去重、已同步提示；取消通知横幅，仅保留 Toast；双数据源更名。

## v23（完整数据修复）
- 修正 muscle 单位口径（kg 映射为 muscleKg，不再当百分比再乘体重）。

## v22（PR 广播版）
- 支持体脂秤 App 的 `MEASUREMENT_SYNC` 显式广播数据源。

## v21（官方协议版）
- 首版：改用 openScale 官方同步协议作为数据源，独立包名 `com.health.openscale.sync`，与 Miuix 桥接模块共存。
