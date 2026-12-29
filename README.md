# 简记账（Ledger）

一款面向 Android 14 及以上设备的离线优先记账应用，基于 Jetpack Compose 与 Miuix（HyperOS 设计语言）构建，支持自然语言快速记账、多维度统计与环比分析、月度总预算与分类预算管理、高德定位记录、`.xls` 账单批量导入，以及基于 WebDAV 的无中心增量同步与端到端加密备份。

当前版本 2.2.0（`versionCode = 32`）。

## 核心功能

- **快速记账与智能匹配**：总览页输入自然语言文本即可自动解析金额、备注与时间；内置 `BrandMatcher` 五级匹配引擎与备注历史联想，结合用户确认学习偏好自动归类。
- **高级记账与自定义键盘**：提供支持加减运算的自定义计算器键盘，适配系统 IME 与 `enableEdgeToEdge` 边到边布局；支持切换收支、选定精确账单时间，并自动获取当前定位地址。
- **预算管理**：支持同时配置**月度总预算**与**一级分类预算**，总览页通过 `BudgetCardPager` 展示月度收支结余、预算进度及日均剩余额度。
- **统计与下钻分析**：支持日常（本周逐日）/ 月 / 年三种统计模式，提供柱状图、分类占比排名与上周期环比对比（↑/↓ 百分比与差额），点击分类条目可下钻查看对应账单列表。
- **WebDAV 增量同步与备份**：无中心协调文件设计，通过 `PROPFIND` 发现设备批次并按 Last-Write-Wins（LWW）合并；支持多用户子目录隔离、Gzip 传输压缩、可选 AES-256-GCM 加密与 SQLite 数据库自动备份。
- **账单导入与数据检查**：支持通过系统文件选择器（SAF）导入 `.xls` 账单并预览匹配结果；提供「数据库检查」工具识别并安全清理内容重复的冗余记账条目。
- **主题与玻璃拟态**：支持跟随系统 / 浅色 / 深色三种主题模式，底栏与弹层采用 Miuix 玻璃拟态（Android API 33+ 运行时着色器渲染，不支持设备自动降级为纯色表面）。

## 快速开始

### 环境要求

- **运行环境**：Android 14（API 34）及以上
- **编译环境**：JDK 17+、`compileSdk = 37`（`buildToolsVersion = "36.1.0"`）、Gradle `9.3.1`

### 配置与构建

1. 克隆仓库并进入项目根目录。
2. （可选）如需使用自己的高德定位配额，修改 `app/src/main/AndroidManifest.xml` 中的高德 API Key：
   ```xml
   <meta-data
       android:name="com.amap.api.v2.apikey"
       android:value="替换为你的高德Key" />
   ```
3. 使用 Gradle Wrapper 构建或运行测试：

| 命令（Linux/macOS） | 命令（Windows PowerShell） | 说明 |
|---|---|---|
| `./gradlew assembleDebug` | `.\gradlew.bat assembleDebug` | 构建 Debug APK |
| `./gradlew assembleRelease` | `.\gradlew.bat assembleRelease` | 构建 Release APK（已启用 R8 混淆与签名配置） |
| `./gradlew testDebugUnitTest` | `.\gradlew.bat testDebugUnitTest` | 运行本地 JVM 单元测试 |
| `./gradlew lint` | `.\gradlew.bat lint` | 运行 Android Lint 静态分析 |

> **工具链提示**：当前项目使用 Kotlin `2.5.0` 与 AGP `9.1.0`；执行 `assembleRelease` 时，AGP `9.1.0` 内置的 R8 在读取 Kotlin `2.5.0` metadata 时会输出兼容性警告，但不影响生成 APK。涉及序列化或反射类改动后建议实机验证 Release 包。

高级记账的分类卡内可切换父分类和子分类，并显示已选分类的完整路径。历史备注随底部记账卡向上展开时，分类卡折叠为标题和已选路径一行，历史收起后恢复网格。最新匹配结果直接更新分类路径，名称、品牌和提示词未命中时，可按完整备注匹配最近一笔历史账单，手动选类优先。收起系统输入法可继续使用纯色圆形数字键盘。应用的文本输入框共用无边框组件，灰底随浅色和深色主题切换，焦点由光标反馈。

### 应用更新与发布

- 每次进入应用前台会异步检查 GitHub 正式版。「关于 → 检查更新」也可以手动检查。发现新版后可下载，应用校验安装包后交给 Android 系统安装。首个包含更新入口的版本需要先覆盖安装一次。
- PR 和 master 更新触发单测与 Debug 构建。正式发布时，递增 `app/build.gradle.kts` 的 `versionCode`，同步 `versionName` 与版本文档，再推送对应的 `vX.Y.Z` 标签。工作流验证签名 APK，上传 `ledger.apk` 和 `update.json` 到 Release 草稿。完成旧版覆盖安装验收后，再公开草稿。
- Actions 签名配置使用仓库 Secrets `LEDGER_KEYSTORE_BASE64`（原发布签名库的 Base64 编码）、`LEDGER_STORE_PASSWORD`、`LEDGER_KEY_PASSWORD`，以及可选仓库变量 `LEDGER_KEY_ALIAS`（默认 `release`）。沿用现有发布证书，保证已安装用户可以覆盖升级。
- 本地签名从 `LEDGER_KEYSTORE_PATH`、`LEDGER_STORE_PASSWORD`、`LEDGER_KEY_ALIAS`、`LEDGER_KEY_PASSWORD` 环境变量读取，也可在个人 Gradle 属性文件中配置 `ledgerKeystorePath`、`ledgerStorePassword`、`ledgerKeyAlias`、`ledgerKeyPassword`。签名库路径默认 `app/release.keystore`。


### WebDAV 同步配置

1. 打开应用，进入「关于 → 设置 → 数据同步设置」。
2. 配置 WebDAV 服务器地址、账号与密码，并点击「测试连接」（自动校验连通性并创建远程目录）。
3. 配置「同步身份」（用户名用于隔离多用户子目录，可选填加密密码以启用 AES-256-GCM 加密）。
4. 按需开启「自动同步」与「自动备份（SQLite 数据库）」。

开启自动同步后，应用每次进入前台时触发一次同步。停留在前台时，可以通过总览或设置手动拉取。记账后退到后台，待发送账单会由 Android 安排在联网时上传，临时失败会自动重试。

## 技术栈与架构概览

| 领域 | 选型与版本 | 用途说明 |
|---|---|---|
| 语言与编译 | Kotlin `2.5.0` / KSP `2.3.7` / AGP `9.1.0` | 主体开发语言与注解处理 |
| UI 框架 | Jetpack Compose (BOM `2026.02.00`) + Miuix `0.9.5-rc05` | HyperOS 风格界面、`miuix-glass` 玻璃拟态、`miuix-preference` 设置控件与 `MiuixIcons.Symbol` 符号图标 |
| 架构与注入 | MVVM（`StateFlow` + Repository）+ Hilt `2.60.1` | 单向数据流与全局依赖注入 |
| 本地持久化 | Room `2.7.0-beta01`（DB v15）+ Paging 3 (`3.3.5`) | 离线数据存储、软删除与账单分页加载 |
| 网络与序列化 | OkHttp `4.12.0` + Kotlinx Serialization `1.7.3` | WebDAV 协议通信与同步批次/快照序列化 |
| 后台发送 | WorkManager `2.11.2` | 调度联网发送任务及网络故障重试 |
| 导入与定位 | Apache POI `5.2.5` + 高德定位 SDK `6.5.1` | `.xls` 账单解析与一次性定位获取 |

### 架构设计要点

- **UI 适配隔离层**：页面不直接散落依赖上游实验性 Miuix API，而是优先通过 `app/src/main/java/com/verdantgem/ledger/ui/components/miuix/LedgerMiuixComponents.kt` 中的统一封装与官方 `miuix-glass` / `miuix-preference` 组件、主题（`ui/theme/Theme.kt`）接入，便于追踪 Miuix 版本演进。
- **离线优先与无锁远程合并**：账单和 `sync_change_log` 在同一个 Room 事务中提交。每台设备仅向自己的 `changes/{deviceId}/` 目录追加不可变批次。接收端落库后更新游标，失败的批次会留给后续同步。已有快照仍可读取，自动快照清理处于暂停状态。
- **主要目录结构**：
  - `app/src/main/java/com/verdantgem/ledger/data/`：Room 实体/DAO/数据库、WebDAV 同步与加密、高德定位、`XlsImporter` 与仓库层
  - `app/src/main/java/com/verdantgem/ledger/domain/`：自然语言解析器（`SmartParser`）与品牌匹配引擎（`BrandMatcher`）
  - `app/src/main/java/com/verdantgem/ledger/ui/`：主题、Miuix 适配组件、通用组件与各功能页面（总览、记账、分类、统计、预算、设置）
  - `app/src/test/java/com/verdantgem/ledger/`：本地单元测试

更多开发规范、数据库迁移历史、同步/IME 设计约束与已知坑点，请阅读 [AGENTS.md](AGENTS.md)。

## 下载与许可

- 安装包发布：[GitHub Releases](https://github.com/LovelyToaster/Ledger/releases)
- 本项目仅供个人学习与研究使用。
