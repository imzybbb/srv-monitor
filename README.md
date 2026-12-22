# SrvMonitor

安卓端监控面板，用于查看阿里云 ECS（`8.148.78.144`）的实时运行指标与服务状态。

Kotlin + Jetpack Compose 单 Activity，界面遵循 [de-ai-ui](https://github.com/tinydesign-wq/chris-skills) 规范：中性深色底 + 单主色、8px 栅格、无装饰 Emoji、等宽数字。

## 功能

- 每 5 秒轮询 `http://8.148.78.144:8791/metrics`（前台时生效，暂停即停），支持下拉刷新与右上角按钮手动刷新
- KPI：CPU 占用、内存（已用 / 总量）、磁盘（已用 / 总量 / 百分比）、平均负载（1m / 5m / 15m）、运行时长
- 服务状态：SnowLuma、轻量汐、OneBot 客户端连接数、电脑 worker
- 网络：累计接收 / 发送（MB）
- 底部显示上次更新时刻；请求失败时保留上次数据并提示「连接失败」

## 数据源

```
GET http://8.148.78.144:8791/metrics
X-Bridge-Token: <token>
```

返回字段：`ok, ts, host, uptime_sec, load[3], cpu_pct, mem{total_mb,available_mb,used_mb,swap_total_mb,swap_used_mb}, disk{total_gb,used_gb,pct}, net{rx_mb,tx_mb}, services{snowluma,qinglixi,ws_clients,pc_worker}`

服务端需允许来自手机的明文 HTTP 访问；App 侧已开启 `usesCleartextTraffic`。

## 构建

GitHub Actions（`.github/workflows/build-apk.yml`）在推送 `main` 时自动执行 `gradle assembleDebug`，产物为 artifact `srv-monitor-debug-apk`（`app-debug.apk`）。

本地构建需 JDK 17 与 Android SDK（compileSdk 35）：

```bash
gradle assembleDebug
```

## 目录

```
app/src/main/java/com/imybbb/srvmonitor/
  MainActivity.kt
  data/MetricsModels.kt        指标数据模型
  data/MetricsRepository.kt    OkHttp 请求与 JSON 解析
  ui/theme/Tokens.kt           颜色 / 间距 / 圆角 / 字号 token
  ui/components/Icons.kt       1.5dp 线性图标（Canvas 绘制）
  ui/components/Cards.kt       KPI 卡片、进度条、服务行等组件
  ui/MonitorScreen.kt          页面与轮询状态
```

## 许可

MITNC-1.0，见 [LICENSE](LICENSE)。
