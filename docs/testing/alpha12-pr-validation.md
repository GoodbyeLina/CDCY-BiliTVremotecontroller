# alpha.12 任务交付验证

代码基于上游 main 047c123，应用版本为 3.0.0-alpha.12，versionCode 14，CORE_API 为 3。

## 关联任务

| 任务 | 本次提交材料与当前状态 |
|---|---|
| #13 分 P 选择与顺序播放 | 保存每 P 的名称与 CID，提供选集和节目单具体分 P 选择。补充播放后媒体会话消失时的切集，以及正常结束与提前中断的区分。自动化通过后仍需以乔治卡林等实际内容复测。 |
| #14 监控、定时与后台 | 提交后台前台服务、CPU/Wi-Fi 锁取证、电池豁免申请、监控状态更新及连续播放策略。小米 Android 15 息屏长播和真实开播抢播仍待现场验收。 |
| #11 VPN 播放失败 | 自动代理地址优先 Wi-Fi / 以太网，补充路由与网络诊断。VPN 开关对照仍待同设备实测。 |
| #10 直播播放现场问题 | 直播断流后查询是否仍在开播并有限恢复。随机音乐和长播退出仍需现场证据闭环。 |
| #12 切换卡住与停止竞态 | 停止成功后启动的主线修复已经合入。用户此前确认切换问题解决，本次保留原有回归并补充取消的队列准备请求保护。 |

本 PR 使用关联说明保留验收跟踪。自动化通过不替代电视现场验收。

## 验证命令

使用 JDK 17、Gradle 8.10.2 和 Android SDK 35。

```bash
gradle :core:cleanTest :app:cleanTestDebugUnitTest :core:test :app:testDebugUnitTest \
  --offline --no-build-cache --no-daemon --console=plain
gradle :app:assembleRelease --offline --no-daemon --console=plain \
  -x lintVitalAnalyzeRelease -x lintVitalRelease
```

Release 沿用现有 debug 签名，证书 SHA-256 为 e3e63ea90b7158be8f9f1ef65d1c11ceb6ef91e4318566a439bca59cf35c5c5b。release lint 沿用本机交付构建的跳过方式。

## 交付物

- APK 位于 `dist/TVStationRemote-3.0.0-alpha.12-field.apk`。
- SHA-256 记录在 `dist/SHA256SUMS.txt`。
- 对应文件 SHA-256 为 4118430752ad95a2b0576fd142af43a4dcc874bfaeed4bb6cf1902392f49cf8d。
- 版本说明位于 `docs/releases/alpha12-field.md`，前序现场修复与权限说明一并保留。

用户原始诊断日志未纳入提交。

## 2026-12-11 本次核验结果

禁用测试缓存后实际执行核心 228 项、App 65 项，共 293 项，失败、错误和跳过均为 0。源码 Release 构建通过，产物与交付 APK 的 SHA-256 一致，签名核验通过。
