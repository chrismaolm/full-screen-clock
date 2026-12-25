# 静夜时钟 · full-screen-clock app 安卓
<img width="5375" height="1153" alt="image" src="https://github.com/user-attachments/assets/48f286f2-f2db-46e3-8462-7083859cd822" />

> 插上电源，让屏幕安静下来。

一款面向 **OLED 充电场景** 的极简全屏数字时钟：充电时自动进入横屏沉浸时钟，支持自定义背景、多套时钟样式与字体、夜光柔暗调光、OLED 防烧屏保护，以及随天气 / 运动剧本轮播的底部微景观动画。


## 核心场景

- **充电自动触发**：插入充电器后自动进入全屏时钟（可限定「仅横屏充电」触发），拔掉电源自动退出并可选择返回系统桌面；同时提供系统级 **DreamService 充电屏保**，可在系统「屏保设置」中选中「静夜充电时钟」，实现锁屏 / 底座级自动唤醒
- **夜间友好**：默认 18% 屏幕亮度 + 15% 软件柔暗遮罩 + 琥珀色温数字，支持上下滑动实时调光，低亮度时自动进入环境光（Ambient）模式进一步压低对比度
- **不打扰**：隐藏状态栏与导航栏，仅保留顶部极小的 `100% ⚡` 电量标识；点按屏幕呼出毛玻璃 HUD，4 秒后自动隐去

## 功能特性

| 模块 | 能力 |
|---|---|
| 自动触发 | 监听 `ACTION_POWER_CONNECTED` / `ACTION_POWER_DISCONNECTED` 与粘性 `ACTION_BATTERY_CHANGED`，边沿触发进入 / 退出；识别交流电 / USB / 无线充 / 底座；支持「充电时自动进入」「仅横屏充电触发」「断开充电退出时钟」「断开时返回桌面」「时钟强制横屏」「保持屏幕常亮」 |
| 时钟样式 | 4 种可切换样式：**建筑几何**（双圆角卡片式）、**复古翻页**、**复古数码**（七段数码管）、**极简指针**；3 种数字字体（Outfit 现代 / Inter 极简 / JetBrains Mono 等宽）；5 种数字色温（纯净 / 琥珀 / 雾绿 / 冰蓝 / 暮粉） |
| 显示元素 | 24 小时制、秒数、日期、电量、呼吸冒号开关；冒号以 1.2s 周期柔和呼吸（1 → 0.28 透明度） |
| 背景定制 | 6 种背景：纯黑 / 碳灰 / 暮光 / 夜阑 / 暗纹 / **自选照片**；通过零权限 Photo Picker 选图，复制到应用内部存储 `custom_clock_bg.jpg` 以跨重启持久化；背景暗化遮罩 0–85% 可调 |
| 亮度与柔暗 | 可跟随系统亮度，或自定义 1%–100% 屏幕亮度（默认 18%）；软件柔暗遮罩 0–75%（默认 15%）；全屏页上下滑动直接调光并显示百分比胶囊 |
| OLED 防烧屏 | **平滑像素偏移**（微幅 / 标准 / 广域；平滑 / 30 秒 / 60 秒节奏）与 **微光呼吸降噪**（14 秒周期 1 → 0.88 透明度），默认均开启 |
| 底部微景观动画 | 占据底部约 34% 屏幕高度，600ms Crossfade 轮播 **28 个手绘剧本**：20 个天气微景观（晴 / 阴 / 雨雪 / 刮风 / 雷电 × 4）+ 8 个运动微景观（篮球 / 足球 / 拳击 / 赛车 × 2），每 18–24 秒随机切换；数字时钟正下方另有 5 种轻量微动画（呼吸光点 / 微缩指针 / 充电波纹 / 星芒闪烁 / 微光律动） |
| 天气预设 | 内置北京、上海、深圳、杭州、成都 5 个城市的今日 / 明日天气预设与穿衣、通勤、睡眠建议，可手动指定天气类型驱动动画配色与剧本 |
| 手势与 HUD | 单击切换毛玻璃控制条（返回 / 换样式 / 换剧本 / 调光 / 换背景 / 防烧屏 / 横竖屏锁定），弹窗打开时对背景施加 18dp 模糊（Android 12+）；上下滑动调光 |

## 技术栈

- **语言与构建**：Kotlin 2.4.21、Android Gradle Plugin 9.1.1、Gradle Version Catalog（`gradle/libs.versions.toml`）、Java 11 编译目标、KSP、Secrets Gradle Plugin、Google Services Plugin（`WARN` 缺失 `google-services.json`）
- **UI**：Jetpack Compose（BOM 2026.06.01）、Material 3、Navigation Compose、Edge-to-Edge、毛玻璃弹窗（`FrostedSheet`）、弹性点击反馈（`bouncyClickable`）
- **架构**：MVVM + 单向数据流
  - `MainActivity.kt`：Edge-to-Edge、锁屏显示 / 点亮屏幕窗口标志、主题与 Toast 编排
  - `ui/navigation/AppNavHost.kt`：充电边沿触发自动进入 / 退出时钟的核心状态机
  - `ui/ClockViewModel.kt`：设置与电池状态合并为 `ClockUiState`，封装全部偏好更新
  - `data/BatteryMonitor.kt`：系统广播监听与充电来源解析（`callbackFlow` + `distinctUntilChanged`）
  - `data/SettingsRepository.kt`：DataStore Preferences（`quiet_clock_prefs`）持久化 30 余项偏好与自定义背景导入
  - `domain/model/`：时钟样式、字体、色温、背景、防烧屏、天气 / 运动剧本与莫兰迪配色定义
  - `ui/components/`：时钟渲染器（`ClockThemeRenderer`）、复古翻页 / 数码管绘制、天气与运动舞台 Canvas、微动画、亮度 / 背景 / 防烧屏弹层
  - `service/ClockDreamService.kt`：官方 `DreamService` 系统屏保实现（含 Compose 生命周期与横屏旋转适配）
- **本地存储**：DataStore Preferences；自定义背景图片存于 `filesDir`；**无数据库、无账号、无网络请求**
- **版本信息**：`applicationId = com.aistudio.quietclock.xkmzqr`，`minSdk 24` / `targetSdk 37` / `compileSdk 37`，`versionName 1.0`（`versionCode 1`）
- **权限**：`AndroidManifest.xml` 未声明任何运行时权限；系统屏保服务受 `android.permission.BIND_DREAM_SERVICE` 保护；选图使用零权限 Photo Picker

## 构建与部署

前置条件：JDK 17+、Android SDK 37、Android Studio 或命令行 Gradle。**无需 Firebase 配置即可完整运行**（`googleServices` 缺失策略为 `WARN`）。

```bash
./gradlew assembleDebug          # 构建 Debug APK
./gradlew installDebug           # 安装到已连接设备
./gradlew test                   # 本地单元测试
./gradlew connectedAndroidTest   # 设备 / 模拟器测试
```

**启用系统级充电屏保**：安装后在「设置 → 系统充电屏保」跳转到系统屏保设置，选择「静夜充电时钟」；部分机型还需在系统「充电时启动屏保」选项中开启。

**发布签名**：`app/build.gradle.kts` 中 release 使用 `my-upload-key.jks`（可通过环境变量 `KEYSTORE_PATH`、`STORE_PASSWORD`、`KEY_PASSWORD` 覆盖，keyAlias 为 `upload`），debug 使用 `debug.keystore`。

## 费用与授权

- **应用本身**：仓库内无内购、广告、订阅、账号或计费代码，也未附带 `LICENSE` 文件；作为个人 / 学习项目可自由构建使用，若要开源分发请先补充许可证。
- **运行成本**：全部渲染、动画、解析与存储均在本地完成，无服务器与第三方 API 费用。
- **硬件提示**：长时间高亮度静态显示仍可能造成 OLED 烧屏，建议保持默认的像素偏移与低亮度设置。

## 注意事项

- **天气与运动剧本为内置预设**：`DefaultCityWeatherPresets` 是静态城市数据，动画通过预设天气或手动覆盖的天气类型驱动，**并未接入实时天气 API**。
- **应用内自动触发依赖进程存活**：系统级「插电即亮、锁屏显示」请通过 `ClockDreamService` 在系统屏保中启用；两者可同时配置。
- 低电量（≤20%）或环境光模式会自动降低动画复杂度与对比度，以减少功耗和夜间刺激。
- `.env.example` 中的 `GEMINI_API_KEY` 为模板占位且已注释，`metadata.json` 声明的 `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` 属 AI Studio 模板信息；`build.gradle.kts` 中 Firebase / Room / Retrofit 等依赖均被注释，当前代码**未使用** Gemini 或任何云端服务。
- 自定义背景以 JPEG 流保存到应用内部目录，清除应用数据会一并删除。

## 目录结构

```text
.
├── app/
│   ├── build.gradle.kts                 # 应用配置 / 签名 / 依赖
│   └── src/main/
│       ├── AndroidManifest.xml          # Activity、DreamService 与锁屏显示配置
│       ├── java/com/example/
│       │   ├── MainActivity.kt          # Edge-to-Edge 与窗口标志
│       │   ├── data/
│       │   │   ├── BatteryMonitor.kt    # 充电状态与电源类型监听
│       │   │   └── SettingsRepository.kt# DataStore 偏好与自定义背景导入
│       │   ├── domain/model/            # ClockModels / WeatherModels / SportModels
│       │   ├── service/ClockDreamService.kt # 系统充电屏保
│       │   └── ui/
│       │       ├── ClockViewModel.kt
│       │       ├── navigation/AppNavHost.kt # 充电自动触发状态机
│       │       ├── screens/             # HomeScreen / ClockScreen / SettingsScreen
│       │       ├── components/          # 时钟样式、舞台 Canvas、微动画、控制弹层
│       │       └── theme/               # 主题、字体与配色
│       └── res/values/strings.xml       # 中文界面文案
├── metadata.json / .env.example
├── build.gradle.kts / settings.gradle.kts
└── gradle/libs.versions.toml            # 依赖版本目录
```
