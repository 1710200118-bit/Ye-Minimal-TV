# 叶音乐 TV（Ye Music TV）

独立 Android TV 音乐聚合播放器，目标设备 Android 11 / 海信电视。

## 当前首版能力
- 电视横屏深色界面，遥控器方向/确认键可操作搜索结果
- 聚合 Audius 与 Internet Archive 音频搜索
- Audius 在线流播放；Archive 读取资源元数据并尝试播放可用音频文件
- 播放、暂停、上一首、下一首

## 重要说明
本项目不绕过付费墙、不破解 DRM、不抓取或转发未经授权的商业音乐。搜索覆盖范围取决于各来源开放 API；搜索到的作品不代表均可在所有地区播放或均为免版权作品。使用者应遵守作品许可和来源平台条款。

## 构建
在此目录运行：
`gradle assembleDebug`

APK：`app/build/outputs/apk/debug/app-debug.apk`
