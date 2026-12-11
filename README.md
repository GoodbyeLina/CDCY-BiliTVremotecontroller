# B站直播遥控器

用手机管理 B站视频和直播，让电视播放你想看的内容。

B站直播遥控器是一款原生 Android App。你可以把视频、直播间和合集添加到手机内容库，再选择内容交给电视播放，也可以组合节目单、设置定时播放，或关注直播间的开播状态。

项目已具备基本播放和内容管理功能，目前处于 Alpha 迭代阶段，正在改善播放稳定性、遥控操作和新用户配置体验。

[下载安装](#安装与首次使用) · [任务看板](https://github.com/users/GoodbyeLina/projects/1) · [认领开发任务](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/4) · [反馈问题](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues)

## 可以做什么

| 功能 | 说明 |
|---|---|
| 视频与直播导入 | 通过 BV 号、直播间号、网页链接或支持的分享链接添加内容，支持批量导入 |
| 内容库 | 保存视频、直播间和合集，支持搜索、收藏与最近播放 |
| 合集与节目单 | 展开合集或系列，将视频内容加入节目单，调整顺序并依次播放 |
| 电视播放控制 | 连接电视，启动指定内容、切换内容和停止播放 |
| 定时播放 | 设置每日或按星期重复的播放任务 |
| 开播监控 | 关注指定直播间，配置开播通知和优先级抢播规则 |
| 自检与诊断 | 检查连接和播放器状态，查看操作记录并导出诊断日志 |

视频基本播放和部分电视遥控操作已有真机反馈。直播稳定性、节目单自动切换、定时、锁屏后台运行及下播恢复仍需持续联调与验收，具体进展可在任务看板查看。

## 怎么工作

手机负责解析 B站内容、管理节目单、监控开播和转发媒体数据，通过 ADB 控制电视启动 mpv 播放器。电视负责实际播放画面与声音。

```text
B站视频／直播
      ↓
手机 App
内容管理 · 播放编排 · 媒体转发
      ↓
电视上的 mpv 播放器
```

当前版本通过局域网连接手机与电视。播放过程中，手机需要保持联网，并允许 App 持续运行。

## 安装与首次使用

### 准备设备

- 一台 Android 8.0 或以上的手机。
- 一台支持安装 mpv、开启 ADB 网络调试的 Android 电视或电视盒子。
- 手机与电视处于同一局域网，且设备之间能够互相访问。

电视端需要先安装 mpv，并开启 ADB 网络调试。不同品牌电视的设置方式有所差异，首次连接时需要在电视上确认调试授权。

### 下载 App

当前版本为 **3.0.0-alpha.7**，versionCode **9**，Android 包名为 `tvrc.app`。本次发布使用已有 Debug 签名安装包，支持 Android 8.0 及以上。

本分支源码包含 **alpha.8 候选修复**，通过统一的播放器停止与启动流程处理切换卡住和黑屏，已通过自动化回归，等待电视现场验收。进展见 [PR #3](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/pull/3)。

[下载 alpha.7 APK](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/raw/refs/heads/main/dist/TVStationRemote-3.0.0-alpha.7.apk) · [查看全部安装包](dist/) · [查看 SHA-256 校验文件](dist/SHA256SUMS.txt)

安装包 SHA-256

```text
01aeea4decad9b774b3516f2643786defd2729e2687b39c46a9fd30109e9d5d7
```

下载后安装到手机。系统提示时，允许当前浏览器或文件管理器安装应用。同签名的三代 App 可以覆盖安装，保留原有配置和内容库。

### 完成第一次播放

1. 打开 App，进入“设备”页。
2. 填写电视 IP 和 ADB 端口，端口通常为 `5555`，以电视实际配置为准。
3. 保存配置，点击“开始自检”。
4. 如果电视弹出 ADB 调试授权，在电视上选择允许。
5. 确认电视连接和播放器检查通过。
6. 回到“内容库”，粘贴 B站视频链接、BV 号或直播间信息，导入后点击播放。

连接成功后，可以继续添加内容、整理节目单，再按需要启用定时或开播监控。

## 接下来准备做什么

欢迎参与开发、设计和真机测试。当前重点推进以下工作。

| 方向 | 目标 | 任务 |
|---|---|---|
| 新版分享链接 | 适配 B站手机端新增的 `bili2233.cn` 短链 | [#5](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/5) |
| 遥控器首页 | 让常用电视操作集中在主界面，改善单手操作体验 | [#6](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/6) |
| 跨网络连接 | 优先通过 ZeroTier 验证手机移动网络连接家中电视 | [#7](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/7) |
| 播放器安装引导 | 帮助新用户完成电视端 mpv 的下载、安装、检测和试播 | [#8](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/8) |
| 电视唤醒 | 后期按电视型号完善息屏、待机与休眠唤醒 | [#9](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/9) |

同时继续处理直播播放失败、VPN 环境播放异常、切换视频卡住、视频分 P 支持，以及自动化场景的真机验收。

各项任务的背景、样例和验收条件已发布在 Issues 中，可以通过看板查看进度。

[查看任务看板](https://github.com/users/GoodbyeLina/projects/1) · [查看全部待办与认领方式](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/4)

## 遇到问题怎么反馈

先打开“设备 → 诊断 → 查看诊断”，检查失败发生在哪一步。需要进一步排查时，可点击“导出诊断”，按照 App 显示的路径获取文件。

提交 Issue 时，请尽量提供以下信息。

- App 版本、手机型号和 Android 版本。
- 电视或盒子的型号，以及 mpv 版本。
- 手机与电视的网络环境，是否开启 VPN。
- 操作步骤、出现问题的时间和实际现象。
- 相关链接、错误提示及对应诊断记录。

公开上传诊断前，请检查其中的设备地址、配置和链接等信息，按需遮盖个人数据。

[提交问题](https://github.com/GoodbyeLina/CDCY-BiliTVremotecontroller/issues/new) · [查看排障指南](docs/user/log-troubleshooting.md)

## 参与开发

欢迎贡献代码、交互设计、问题复现和设备兼容性测试。

1. 在任务总入口或看板中选择任务。
2. 在对应 Issue 下留言认领，说明实现思路。
3. 与维护者确认范围后开始开发。
4. 提交关联该 Issue 的 PR，并附上验证结果。
5. 涉及电视播放、后台运行或唤醒的修改，补充实际设备测试记录。

### 工程结构

```text
app/         Android 界面、后台服务与设备操作
core/        播放编排、B站解析、媒体代理与 ADB
docs/        设计、开发、排障与测试文档
dist/        已发布的 APK
tools/       调试与验证工具
ui参考/      界面原型与设计参考
相关文件/    早期实现存档
```

### 本地构建

开发环境需要 JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0。

首次构建前，将 `gradle.properties` 中的 `org.gradle.java.home` 调整为本机 JDK 17 路径，并通过 Android Studio 或 `local.properties` 配置 Android SDK 路径。

在仓库根目录执行测试和 Debug 构建。

```bash
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug
```

Windows 使用以下命令。

```powershell
.\gradlew.bat :core:test :app:testDebugUnitTest :app:assembleDebug
```

APK 输出位置为 `app/build/outputs/apk/debug/app-debug.apk`。

[详细需求与验收记录](docs/requirements-v3.md) · [开发记录](docs/dev/) · [MIT 许可证](LICENSE)

## alpha.10 现场修复候选

新增分 P 名称、选集、顺序播放及节目单分 P 选择。修补未知播放状态误跳集、点播精确续传、直播断流有限恢复与后台取证。当前候选仍待手机和电视现场复测，详见 [现场修复说明](docs/releases/alpha10-field.md)。


## alpha.11 后台运行权限入口

设备页新增电池优化豁免状态和系统申请按钮，以及后台运行与自启动设置入口。授权由用户在手机系统中确认。详见 [本版说明](docs/releases/alpha11-field.md)。

## alpha.12 连续播放候选

修补首集结束后媒体会话消失时的切集、提前中断断点恢复及连续播放策略冲突，包含前序分 P 选集和后台权限入口。提供 [候选 APK](dist/TVStationRemote-3.0.0-alpha.12-field.apk)、[校验文件](dist/SHA256SUMS.txt)、[版本说明](docs/releases/alpha12-field.md) 与 [任务验证材料](docs/testing/alpha12-pr-validation.md)。电视现场验收仍在进行。
