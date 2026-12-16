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

## 模块 1：统一搜索（开发中）

- Retrofit + OkHttp 封装 Audius 开放音源搜索，连接 5 秒、读取 8 秒、总调用 10 秒超时。
- 统一返回 `AppResult<SearchResult>`，区分超时、网络错误和无结果；协程取消会向上抛出，不会把取消误报为失败。
- 支持分页参数、歌曲标题/歌手/时长/封面映射。
- Room 保存最近 12 条搜索历史，支持删除、清空和 Flow 观察。
- 本地拼音匹配支持汉字、全拼和首字母；提供热门关键词与历史筛选。
- 现有电视页面增加本地搜索历史与热门关键词快捷按钮；搜索请求可取消，避免旧请求覆盖新结果。
- 国内商业平台目前只提供官方搜索跳转，不伪装成已接入的开放 API，也不绕过付费或 DRM。

模块 1 当前实现的是搜索基础设施和 WebView 首页的历史/快捷搜索交互；Room 历史与 Kotlin ViewModel 已建立，尚未将 WebView 历史迁移到 Room。拼音匹配能力已落在 Kotlin 搜索域层，后续原生 Compose 搜索页接入。完成编译和 APK 产物验证后，再进行电视实机验收。


## 模块 2：多音源聚合（开发中）

- Audius 与 Internet Archive 两个公开目录并行搜索；单个音源失败时保留另一个音源的结果。
- Internet Archive 先检索音频条目，再读取条目文件清单，只挑选非私有且有文件大小的 MP3 文件。
- 统一歌曲模型增加 playbackUrl；Audius 使用官方 track stream 路由，Internet Archive 使用条目 MP3 下载路由。
- 按标准化后的歌曲名和歌手去重，结果保留来源标识、封面和音源质量标签。
- 仅标记存在可解析公开音频文件的 Internet Archive 结果为可播放；访问限制、无 MP3 文件或元数据失败的条目会跳过。
- 注意：Internet Archive 条目授权条件因上传者而异；应用只检索公开可访问文件，播放/使用仍需遵守各条目的版权与许可要求。
