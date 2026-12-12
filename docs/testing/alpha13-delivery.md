# alpha.13 功能交付与验收状态

本交付基于上游 main 047c123，应用版本 3.0.0-alpha.13，versionCode 16。包含新增功能需要的分 P、播放队列和后台支持改动。

## 功能与文件

| 功能 | 主要文件 |
|---|---|
| 节目单编辑、排序、星期和时间、直接文本导入 | app/src/main/kotlin/tvrc/app/MainActivity.kt、Store.kt |
| 内容库删除同步、分集展开选择 | MainActivity.kt、Store.kt、Engine.kt |
| 空闲搜索、随机播放收藏 | MainActivity.kt、PlaybackMemory.kt、Engine.kt |
| 电视外部存储与本地视频导入 | TvLocalMedia.kt、MainActivity.kt、TvLocalMediaTest.kt |
| 多台电视 ADB 和播放器批量检测 | SelfTest.kt、MainActivity.kt |
| 视频直链、抖音/爱奇艺/YouTube 分享导入与标题 | WebVideo.kt、Engine.kt、tvrc-web-video.py |
| 后台权限和播放诊断 | BackgroundPermissions.kt、MediaDiagnostics.kt、MainActivity.kt |

## 测试与现场反馈

- 源码完整回归曾强制执行 Core 228 项、App 69 项，全部通过。
- USB 修复和诊断更新后 App 71 项全部通过。Core 本轮未改动。
- Release 构建成功，签名验证通过。离线构建跳过 Release lint，合并前建议在依赖完整环境运行 lint。
- 用户确认监控、定时现场测试完成，手机后台播放超过 30 分钟。此项为用户反馈，保留对手机重启恢复、断网重连等剩余条件的验收。
- 用户此前确认视频切换卡住问题解决。
- 随机音乐被用户判断可能来自电视后台其他音视频应用，根因尚未确认。

## GitHub 任务与剩余问题

| Issue | 交付内容与仍需处理的条件 |
|---|---|
| #10 | 直播诊断和有限恢复已有实现。随机音乐来源仍待确认，需同条件直播长播记录。 |
| #11 | LAN 地址选择与 VPN 网络诊断已有实现。仍需 VPN 开关对照和重连实测。 |
| #12 | 停止竞态、取消队列准备和先停后播回归材料。用户已确认主要切换问题解决，需维护者按验收条件复核。 |
| #13 | 分 P 名称/CID、单集选择、节目单选集和自动续播。真实多 P 连播仍需最终确认。 |
| #14 | 监控、定时、后台权限和保活。用户确认监控、定时、后台超过 30 分钟通过，手机重启恢复和断网重连等仍待补充。 |
| #5 | 新分享域名的样例导入与电视试播仍需按原任务验收。 |
| #6、#7、#8、#9 | 首页设计、ZeroTier、mpv 安装引导和电视电源状态唤醒仍需后续推进。 |

## 新增功能的限制与待办

- 电视 USB 视频仍待用户实机确认。扫描支持常见挂载点，并记录 ROOT、DENIED、SCAN_ERROR。各厂商挂载方式和 ADB 权限可能不同。
- 电视文件管理器能播放不代表 ADB shell 或 mpv 有相同文件权限。文件按电视地址绑定，USB 拔出或挂载路径变化可能导致节目单文件失效。
- 跨站分享解析依赖电脑运行 Python、yt-dlp 和 FFmpeg，手机与电视需能访问电脑服务。服务重启需更新令牌地址。
- 手机直接解析抖音尚待实现。电脑解析方案的真实站点播放仍需现场验证，站点登录、风控及格式变化可能导致失败。
- 视频直链按常见扩展名识别，临时签名地址可能过期。
- 诊断中出现 B 站上游 UPSTREAM_READ / ProtocolException，已有有限重试，具体响应读取异常原因仍待进一步证据。
- B 站账号空间导入已停用，用户可导入单条视频、合集或收藏夹。
- 多设备功能提供批量检测，播放使用当前配置电视。

## 现场调试资料

- [现场清单](alpha13-field-checklist.md)
- [跨站解析教程](alpha13-cross-site-guide.md)

原始诊断包含设备和网络信息，交付文档使用归纳结果。
