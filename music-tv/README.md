# 叶音乐 TV（Ye Music TV）

## V1.3 模块化改造状态

当前基础工程仍保留 V1.2 的 Java WebView 首页和电视遥控器桥接，避免一次性迁移导致现有 APK 无法启动。V1.3 在同一个 Android app module 内先建立 Kotlin 分层包结构；后续模块稳定后，再考虑拆成独立 Gradle modules。

### 当前分层
- `app`：Android Application、Activity、Manifest
- `data`：数据源实现、Repository 实现、Room DAO（后续模块逐步加入）
- `domain`：歌曲、音源、搜索、播放、收藏、历史、歌单等领域模型
- `ui`：Compose for TV 页面与组件（后续逐步迁移）
- `player`：Media3 播放服务与状态（模块 3 实现）
- `network`：Retrofit、OkHttp 客户端与 API（模块 1/2 实现）
- `core`：统一结果、UI 状态、错误类型和日志

### 技术基线
Kotlin 2.0.21、Compose BOM 2024.12.01、TV Material 1.0.0、Retrofit 2.11.0、OkHttp 4.12.0、Room 2.6.1、Coroutines 1.9.0、Media3 1.5.1、Coil 2.7.0。

### 迁移策略
V1.2 现有页面是 HTML/CSS/JS + Java WebView，并非 XML。模块 0 不删除它，也不替换 MainActivity。Compose for TV 先作为新页面技术栈加入，后续以独立 Compose 页面逐步替换，确认功能与焦点导航后再移除 WebView。

### 构建与安装
在 `music-tv` 目录执行：
```bash
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 模块 0 验收
1. 执行 `gradle assembleDebug`，确认 Kotlin/Compose/KSP 插件和依赖可解析。
2. 安装 APK，确认 V1.2 WebView 首页仍可启动。
3. 确认 Android TV 启动入口、横屏和桌面应用名称不变。
4. 本阶段不宣称后台播放、Room 持久化或 Compose 页面已经实现；这些在后续模块逐步落地。