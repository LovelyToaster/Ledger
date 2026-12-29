# 简记账（Ledger）开发与维护指南

本文档为面向开发者与 AI Agent 的权威项目指南，记录当前代码基线、架构决策的原因（*why*）、模块边界与已知坑点。任何版本号、依赖、Schema 或核心设计边界变更时，应同步更新本文档与 [README.md](README.md)。

---

## 1. 项目基线与工具链

- **包名**：`com.verdantgem.ledger`
- **当前版本**：`2.2.0`（`versionCode = 32`，定义于 `app/build.gradle.kts`）
- **Android SDK**：`minSdk = 34`（Android 14）、`targetSdk = 36`（Android 16）、`compileSdk = 37`、`buildToolsVersion = "36.1.0"`
- **核心工具链**（`gradle/libs.versions.toml`、`gradle/wrapper/gradle-wrapper.properties`）：
  - Gradle `9.3.1` / AGP `9.1.0`
  - Kotlin `2.5.0` / KSP `2.3.7` / Kotlinx Serialization `1.7.3`
  - Jetpack Compose BOM `2026.02.00` / Navigation Compose `2.7.7` / `navigationevent-compose` `1.0.2`
  - Miuix `0.9.5-rc05`：`miuix-ui-android`、`miuix-icons-symbol-android`、`miuix-blur-android`、`miuix-material-android`、`miuix-glass-android`、`miuix-preference-android`
  - Hilt `2.60.1` / Room `2.7.0-beta01`（当前数据库版本 `version = 15`）/ Paging `3.3.5`
  - OkHttp `4.12.0` / WorkManager `2.11.2` / Apache POI `5.2.5` / 高德定位 `com.amap.api:location:6.5.1`

### 常用命令

- `./gradlew assembleDebug`（Windows PowerShell：`.\gradlew.bat assembleDebug`）— Debug 构建
- `./gradlew assembleRelease` — Release 构建（启用 R8 混淆压缩，签名凭据按 README 配置）
- `./gradlew testDebugUnitTest` — 本地单元测试（`app/src/test/`）
- `./gradlew lint` — Android Lint 静态分析

### 已知工具链坑点（Gotchas）

1. **Hilt 与 Kotlin `2.5.0` 元数据版本冲突**：
   - **原因**：Miuix `0.9.5-rc04+` 使用 Kotlin `2.5.0` 编译，而 Hilt `2.60.1` 注解处理器默认传递依赖 `kotlin-metadata-jvm:2.3.x`（最高仅能读取 `2.4.0` metadata），会在 `:app:hiltJavaCompileDebug` 阶段报错失败。
   - **当前对策**：`app/build.gradle.kts` 末尾保留了 `configurations.configureEach { resolutionStrategy.force("org.jetbrains.kotlin:kotlin-metadata-jvm:2.5.0") }`。在 Hilt 官方升级默认依赖支持 Kotlin 2.5 之前，**禁止移除该强制对齐规则**。
2. **Release R8 警告**：
   - AGP `9.1.0` 随附的 R8 在处理 Kotlin `2.5.0` metadata 时会输出 `An error occurred when parsing kotlin metadata` 警告，当前构建可通过；若修改序列化模型或新增反射依赖，需装机验证 Release 包。
3. **本地 Agent 技能**：
   - `.agents/skills/` 下已平铺安装与 Miuix `0.9.5-rc05` 对齐的 `miuix-components` 与 `miuix-guidelines` 技能（源码在 `.agents/skill-sources/miuix-skill`）；`.agents/` 已列入 `.gitignore`，不会进入 Git 提交。

---

## 2. UI 体系与 Miuix 边界决策

### 2.1 主题边界（固定色板 + 双框架兼容）

- **主主题与校准字体阶梯**：`LedgerTheme`（`ui/theme/Theme.kt`）以 `MiuixTheme` 为主显示主题，提供 `LedgerUiTheme.colorScheme` 与 `MiuixTheme.colorScheme`/`textStyles`；通过 `ledgerMiuixTextStyles()`（`defaultTextStyles(...)`）下调并校准全局字号阶梯（`title1 = 30sp`、`title2 = 23sp`、`title3 = 20sp`、`title4 = 18sp`、`main`/`button`/`paragraph = 16sp`、`body1 = 15sp`、`body2 = 14sp`、`footnote1 = 13sp`、`footnote2 = 12sp`），金额与统计数字统一使用 `TextStyle.tabularNumbers()`（`tnum`）。
- **为何不使用壁纸动态取色**：应用有意使用固定的浅/深色品牌与容器色板（`MiuixLightPalette` / `MiuixDarkPalette`），避免不同系统壁纸破坏收入/支出语义色与卡片对比度。
- **Material 3 兼容层**：`MaterialTheme` 仅用于保留 `dimens`（`ui/theme/Dimens.kt`）以及少量缺少 Miuix 语义对应项的 Material Icons Extended 图标（如分类图标、柱状图、日历等）；排版样式已统一迁移至 `MiuixTheme.textStyles.*`，新写或重构页面优先使用 Miuix 原生组件与 `LedgerUiTheme`/`MiuixTheme` token。

### 2.2 Miuix 适配封装与 `0.9.5-rc05` API 契约

- **稳定边界**：页面通过 `ui/components/miuix/LedgerMiuixComponents.kt`（如 `LedgerMiuixScaffold`、`LedgerMiuixTopAppBar`、`LedgerMiuixDialog`、`LedgerMiuixAlertDialog`、`LedgerMiuixDialogActionRow`、`LedgerMiuixFloatingSheet`、`LedgerMiuixGlassCard`、`LedgerMiuixTabRowWithContour`、基于 `TextFieldState` 的 `LedgerMiuixTextField` 等）以及官方 `miuix-glass` / `miuix-preference` 原生组件（`GlassTopAppBar`、`GlassNavigationBar`、`GlassIconButton`、`GlassSegmentedTabRow`、`GlassDialogButton`、`GlassBottomSheet`、`GlassCard`、`GlassIconDropdownMenu`、`ArrowPreference`、`SwitchPreference`、`RadioButtonPreference`、`NumberPicker`、`TabRowWithContour`）调用 Miuix，隔离上游实验性 API 变更。
- **图标体系（`miuix-icons-symbol`）**：
  - 旧版 `miuix-icons`（`MiuixIcons.Home` / `icon.extended.*`）已在 Miuix `0.9.5-rc03` 移除。
  - Miuix 内置图标统一使用 `MiuixIcons.Symbol.*`（按需单文件导入 `top.yukonga.miuix.kmp.icon.symbol.<Name>`），常规场景通过 `rememberSymbolPainter(MiuixIcons.Symbol.<Name>)` 绘制，需要 `ImageVector` 时（如 `GlassNavigationItem`）通过 `remember { MiuixIcons.Symbol.<Name>.toImageVector() }` 缓存；缺少对应业务语义的图标保留 Material Icons Extended。
- **Glass / Blur / Preference API 边界**：
  - `isRuntimeShaderSupported()` 位于 `top.yukonga.miuix.kmp.material`（由 `miuix-material-android` 提供）；`LocalLedgerGlassBackdrop`、`LocalLedgerGlassTopBarBackdrop` 与 `LocalLedgerGlassControlsEnabled` 由根容器/弹层注入：单层 `rememberLayerBackdrop` 仅记录正文内容区域，`topBar` 与 `PopupHost` 均不得被录入其自身所采样的 `backdrop`，防止递归采样异常（其中 `AddRecordScreen` 将 `TopAppBar` 置于 `content` 内，故通过 `LocalLedgerGlassTopBarBackdrop` 仅在 `Scaffold.topBar` 插槽开启 `GlassTopAppBar`）。
  - **官方玻璃管线与全量弹层统一**：底栏使用 `miuix-glass-android` 的 `GlassNavigationBar`（内嵌 `GlassIconButton` 作为 `+` 记账尾随动作）；顶栏在 `LedgerMiuixScaffold.topBar` 且支持 runtime shader 时由 `LedgerMiuixTopAppBar` 分发至 `GlassTopAppBar`（默认开启 `progressiveBlur = true` 并使用 `GlassTopAppBarDefaults.bandBrush(MiuixTheme.colorScheme.background)` 与页面画布融合，支持可选 `isContentScrolled` 驱动；各主要及次级滚动页面通过 `contentPadding` 或首行 `Spacer` 承载 `padding.calculateTopPadding()`，避免外层 `.padding(padding)` 裁剪滚动进入顶栏后方的内容）；页面级与弹窗分段切换在支持 runtime shader 时通过 `LedgerMiuixTabRowWithContour` 接入 `GlassSegmentedTabRow`（使用独立 `rememberLayerBackdrop` 避免自采样），降级分支使用高对比 `TabRowWithContour`；全应用弹窗与快速记账悬浮卡由 `LedgerMiuixDialog`（`OverlayDialog` + `DialogMotion.Glass` + `glassDialogSurface` + `GlassDialogDefaults.ScrimColor`）渲染，操作按钮行由 `LedgerMiuixDialogActionRow` 在玻璃态下分发至原生 `GlassDialogButton`（`Normal`/`Primary`/`Destructive`）；底部抽屉浮层（图标选择、账单分类选择）由 `LedgerMiuixFloatingSheet` 在支持 runtime shader 时分发至 `GlassBottomSheet`（`SheetMotion.Glass` + 可选 `progressiveBlur`），降级分支回落 `OverlayBottomSheet`；弹窗与浮层内分组卡片统一使用 `LedgerMiuixGlassCard`（玻璃上下文委托给 `GlassCard`，降级回落 `MiuixCard`）；`CategoryEditScreen` 顶栏菜单使用放置于内容录制层外 `BoxScope` 的 `GlassIconDropdownMenu` + `glassPopupAnchor`；两种记账方式的历史备注共用主题灰底、圆角和列表内容。历史列表参与各自记账卡的布局，输入时随底部卡片向上展开。分类列表在固定圆角卡片内滚动；文本输入框统一由 LedgerMiuixTextField 封装的 BasicTextField 渲染，使用主题灰底和无边框样式，焦点由光标反馈，错误通过文案及主题错误色提示。早前的自定义 `LedgerGlassOverlay.kt`、`LedgerGlassLens.kt` 与 `SegmentedToggle.kt` 已移除。

### 2.3 返回键与 Navigation Event 协调

- `MainActivity.kt` 为根内容注入独立的 `rememberNavigationEventDispatcherOwner(parent = null)`，原因是 Miuix 0.9.4+ 的弹层内部依赖 `androidx.navigationevent` API，而业务页面当前仍以 `BackHandler` 拦截弹窗、搜索展开态与多选态，独立 root dispatcher 可防止两者抢占或失效。

---

## 3. 键盘与 IME 布局设计

- **Manifest 配置**：`AndroidManifest.xml` 中 `MainActivity` 使用 `android:windowSoftInputMode="adjustNothing"`，配合 `enableEdgeToEdge()` 由 Compose 自行测量 IME，避免系统缩放窗口引起底栏或键盘跳动。
- **`AddRecordScreen` 的绝对值相减模型**：
  - 外层保留 `LedgerMiuixScaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0))` 仅用于向子组件（如 `DateTimePicker` 的 `OverlayDialog`）提供弹窗宿主（`MiuixPopupHost`），实际内容布局忽略 Scaffold padding，改由内部 `Box(Modifier.fillMaxSize().background(...).padding(bottom = imeBottomDp))` 手动接管。
  - `imeBottomDp = WindowInsets.ime.getBottom(density).toDp()`。
  - 自定义数字键盘以 `actualKeyboardDp = maxOf(0.dp, customKeyboardHeight - imeBottomDp)` 计算剩余占位。导航栏占位先缩小，随后裁剪并淡出固定高度的键盘，避免 IME 弹出时重排键位。高级记账和快速记账共用 16 dp 的卡片与输入法间距。

---

## 4. 架构规范与性能约定

- **MVVM 分层**：`Composable UI → ViewModel (StateFlow) → Repository (LedgerRepository) → Room DAO`。
- **依赖注入**：全部通过 Hilt（`@HiltViewModel`、`@AndroidEntryPoint`、`@Singleton`）。
- **分页与聚合**：账单时间轴使用 Paging 3（`pageSize = 20`、`initialLoadSize = 20`）；统计与预算聚合（`SUM` 等）优先在 Room SQL 层完成。
- **线程安全**：所有网络请求、加解密、压缩与文件 IO 必须运行在 `Dispatchers.IO`（`withContext(Dispatchers.IO)`）；高德定位 `LocationProvider.getAddress()` 在 `Dispatchers.Main` 创建并清理 `AMapLocationClient`。
- **Compose 性能红线**：
  - `LazyColumn` / `LazyRow` 必须提供稳定 `key`（Paged 列表使用 `pagingItems.itemKey`）。
  - `filter`、`map`、`associateBy` 等集合派生必须用 `remember` 包装。
  - `collectAsState()` / `collectAsLazyPagingItems()` 集中在 Composable 顶部收集；ViewModel 中的 `stateIn` 使用 `SharingStarted.WhileSubscribed(5000)`。
- **生命周期刷新**：
  - `DashboardScreen`：`ON_RESUME` 时递增 `dashboardEntryKey` 并调用 `viewModel.onResume()`，确保跨天/回前台后日期标签与月度统计即时刷新。
  - `WebDavConfigScreen`：`ON_RESUME` 时调用 `viewModel.loadConfig()` 刷新上次同步时间。
  - `StatisticsScreen`：`ON_PAUSE` 时调用 `viewModel.resetToDefault()` 重置统计模式。

---

## 5. 数据层与 Room Schema（v15）

数据库定义位于 `data/local/LedgerDatabase.kt`（数据库名 `ledger_db`，`version = 15`，`exportSchema = false`），包含 5 张表：

| 实体 | 表名 | 关键设计说明 |
|---|---|---|
| `Category` | `categories` | 一级/二级分类（`parentName == null` 为父分类），含 `prompts`、`syncUuid`、软删除标记 |
| `Record` | `records` | 账单记录，区分 `date`（账单时间，可改）与 `createdAt`（记录时间，只读）；含地址/经纬度、`syncUuid`、软删除标记 |
| `Budget` | `budgets` | 月度预算，以 `categorySyncUuid` 唯一索引区分总预算（`Budget.ALL_EXPENSES_CATEGORY_KEY = "__all_expenses__"`）与一级分类预算 |
| `BrandMapping` | `brand_mappings` | 品牌名到分类的映射（`brandName` 唯一索引），通过 `confirmCount` / `missCount` 记录用户纠偏学习 |
| `SyncChangeLog` | `sync_change_log` | 本地 CUD 变更日志，按 `seq`（UNIQUE）追踪未同步（`synced = 0`）记录 |

### 关键迁移历史

- `MIGRATION_1_2` ~ `MIGRATION_10_11`：补充分类 `prompts`、账单定位字段、预算表、软删除与 `updatedAt`、`syncUuid` 同步键、品牌映射表及索引修复、清理早年跨设备重复类别行。
- `MIGRATION_11_12`：`brand_mappings` 新增 `confirmCount`（历史默认 3）与 `missCount`（默认 0）。
- `MIGRATION_12_13` / `MIGRATION_13_14`：新增 `sync_change_log` 表，并将 `seq` 索引升级为 `UNIQUE` 作为并发兜底。
- `MIGRATION_14_15`：将 `Budget` 从旧单例结构迁移为支持分类预算的多行模型（`categorySyncUuid` + `categoryName`），同时为缺失 `syncUuid` 的历史 `categories` 补齐随机 UUID，保证跨设备分类预算匹配一致。

### 数据库健康检查与去重

- **入口**：「设置 → 数据库检查」（`DatabaseHealthScreen` / `DatabaseHealthViewModel` / `data/repository/DatabaseHealth.kt`）。
- **去重规则**：排除 `id`、`syncUuid`、`createdAt`、`updatedAt` 后，按其余业务内容完全一致分组；每组保留 `createdAt` 最早（若相同取 `id` 最小）的一条，其余执行**软删除**以便同步传播到其他设备。

---

## 6. 核心业务子系统约定

### 6.1 WebDAV 增量同步与自动备份

- **无中心协调架构**：不维护中心锁或状态协调文件。各设备通过 `PROPFIND` 列出远程 `changes/` 与根目录，每台设备只向 `changes/{deviceId}/{batchNum}.json.gz` 追加不可变批次，永不写其他设备目录。
- **合并规则（LWW + 删除平局守卫）**：
  - 按 `syncUuid` 匹配实体，通过 `RecordMergePolicy.shouldApplyRemoteRecord` 判定：`remoteUpdatedAt > localUpdatedAt` 胜出；当 `updatedAt` 相等时，**删除优先**（`remoteDeleted && localDeleted == false`）；更新的编辑时间戳可恢复误删记录。
  - **ID 回退匹配安全守卫**：`mergeSnapshot` 与 `mergeChangeBatch` 中的 `recordsById[remote.id]` 回退匹配必须保留 `byId.syncUuid.isBlank() || byId.syncUuid == remote.syncUuid` 守卫，防止不同设备上相同自增主键 `id` 的两条无关记录互相覆盖。
- **压缩与可选加密**：
  - 传输层统一 Gzip 压缩（含魔数检测兼容旧版未压缩数据）。
  - 启用 `CryptoManager`（AES-256-GCM + PBKDF2-HMAC-SHA256 100,000 轮，格式 `Base64(Salt[16B] + IV[12B] + CipherText)`）时，先内层 Gzip 再加密（标记 `z = true`），避免密文熵过高导致外层 Gzip 失效。
- **多用户隔离**：路径为 `{URL}/简记账/{syncUsername}/`（`Uri.encode` 编码中文和特殊字符）。
- **发送与接收边界**：
  - 账单新增、编辑、导入与软删除在同一个 Room 事务内提交业务行和变更日志。设备目录成功列出后按最大编号追加批次，PUT 使用 `If-None-Match: *`，上传成功后才标记本批日志。
  - WebDAV 目录按 `DAV:` 命名空间解析。下载并合并可用的连续批次，落库后推进游标。目录或批次失败会报告同步阶段，保留失败位置供下一轮重试。
  - 保留旧快照读取，暂停自动快照清理。「重置同步」重新读取快照与批次，并追加发布本机数据，保留远端批次和待发送日志。
  - 删除操作写为软删除（`deleted = 1`），界面过滤 `WHERE deleted = 0`。
- **触发机制**：
  - 开启自动同步时，进程每次进入前台触发一次同步。停留在前台时可通过总览或设置手动拉取。
  - 账单提交后、Room 待发送日志更新、应用启动和退后台时检查发送队列。一次性 WorkManager 任务在联网后发送，临时失败按指数退避重试。
  - 退后台时按独立的自动备份开关上传 `.db.gz` 并保留最近 5 份。
  - 总览和设置仍可手动发起同步，手动及自动同步共用串行入口，设置页显示最近的后台发送错误。

| 文件 | 职责 |
|---|---|
| `data/remote/WebDavClient.kt` | OkHttp WebDAV 操作（`PROPFIND`/`MKCOL`/`GET`/`PUT`/`HEAD`/`DELETE`）；测试连接时先 `MKCOL` 创建目录 |
| `data/remote/CryptoManager.kt` | AES-256-GCM 加解密 |
| `data/remote/SyncSnapshot.kt` | 全量快照基线模型与 Entity ↔ Sync 转换 |
| `data/remote/SyncChangeBatch.kt` | 增量批次数据结构与加解密/压缩包装 |
| `data/remote/RecordMergePolicy.kt` | 记录合并时间平局策略判定 |
| `data/remote/SyncManager.kt` | 串行编排目录发现、快照及增量拉取、合并、推送、备份与重置同步 |
| `data/local/SyncChangeLog.kt` / `SyncChangeLogDao.kt` | 本地变更日志表与查询/标记接口 |
| `data/remote/SyncUploadWorker.kt` | 基于 Room 待发送日志调度 WorkManager 任务，联网发送并处理重试 |

### 6.2 高德定位服务（`LocationProvider`）

- 每次 `getAddress()` 创建一次性 `AMapLocationClient`（高精度模式，单次定位，15s HTTP 超时 / 20s 协程超时），在回调、`invokeOnCancellation` 与超时分支中确保 `stopLocation()` + `onDestroy()` 释放连接。
- 记账页进入后触发定位，退出时通过 `DisposableEffect.onDispose` / ViewModel `onCleared()` 调用 `stopLocation()`；保存前等待 `locationJob?.join()`；`startLocation()` 含防重复 guard（已有有效地址或进行中任务不重复发起）。

### 6.3 记账、智能匹配与时间模型

- **文本解析与匹配**：`SmartParser` 解析输入金额/备注，`BrandMatcher.matchBest(note, allCategories, brandMappings)` 在收入与支出候选中分别匹配后按精确层级择优（同级优先支出），五级优先级如下：
  1. `Category.name` 精确匹配
  2. 品牌映射精确匹配（需 `confirmCount >= 3`）
  3. `Category.prompts` 精确匹配
  4. 品牌映射包含匹配（需 `confirmCount >= 3`）
  5. `Category.prompts` 单向包含（仅 `note.contains(prompt)`）
- **防误覆盖**：`AddRecordScreen` 监听 `note` 自动匹配类别并联动 `isIncome`；手动选择具体分类后锁定选择，手动切换收支后仅在该类型内自动匹配。展开分类本身不锁定自动匹配。
- **备注联想**：`NoteSuggestionPanel` 提供历史备注匹配候选。高级记账在编辑输入时发起联想查询，按当前备注及手动限定的收支类型查询候选文本。优先应用名称、品牌和提示词规则，未命中时按忽略尾部标点的完整备注使用最近一笔有效账单的分类。匹配结果直接更新当前分类，保存使用当前选中的分类。
- **双层时间模型**：`Record.date` 为账单时间（可编辑，支持 `DateTimePickerDialog` 与 `LedgerMiuixDatePickerDialog`），`Record.createdAt` 为系统记录时间（只读）；详情页通过 `RecordDao.updateBillDate()` 修改账单时间。

### 6.4 总览、预算、统计与导入

- **总览时间轴**：`DashboardViewModel` 将分组标签格式化为 `"今天"` / `"昨天"` / 本年 `MM-dd` / 跨年 `yyyy-MM-dd`，并基于近 6 个月记录生成 `dailyAggregates` 每日收支汇总。
- **预算多页卡片**：`DashboardScreen` 使用 `BudgetCardPager` + `CategoryBudgetCard` 展示总预算与分类预算进度，点击跳转 `BudgetEditScreen` 管理。
- **记账与分类管理工作流**：`AddRecordScreen` 和快速记账共用 `CategoryGridTile`。高级记账在固定圆角卡内切换父分类和子分类，选中路径显示在分类卡标题行，历史备注展开时折叠分类网格，收起后恢复原浏览位置。浏览子分类由手动操作触发。快速记账继续使用 `ExpandableCategoryGrid`。高级记账工作台左侧显示可编辑的账单日期时间，右侧显示等宽金额。纯色圆形键盘用 `RecordAmountInput` 进行精确十进制加减，实时显示结果，右列依次为加、减、退格、保存。分类卡和记账卡使用独立的静态画布作为玻璃背景，备注由系统输入法结束编辑，键盘保持 `WindowInsets.ime` 占位模型。分类编辑体系（`CategoryEditScreen` / `CategoryEditDetailScreen` / `TagListScreen`）采用 `background` 画布 + `SmallTitle` + `Card` + `ArrowPreference` + 顶栏 `OverlayIconDropdownMenu`（收纳重置入口）。
- **统计与环比**：`StatisticsViewModel` 支持 `StatsMode.RECENT`（本周逐日）、`MONTH`（当月逐日）、`YEAR`（当年逐月），并通过纯函数 `shiftStatsDate` 归一周期首日后加减防止月末漂移；`StatisticsScreen` 通过 `LedgerMiuixTabRowWithContour` 切换周期与两处联动收支、通过 `StatisticsPeriodStepper`（`< 年月 >` 胶囊步进器）快速切换周期并支持点击中间日期唤起 `LedgerMiuixMonthPickerDialog` / `LedgerMiuixYearPickerDialog`（基于 `LedgerMiuixDialog` + 原生 `NumberPicker` 滚轮与快捷返回本月/今年）、通过 `DetailModeChip` 切换大类/二级明细（二级前缀为 `父类别-子类别`），并以 `Card` 分组承载汇总指标与可点击的 `CategoryRankingList`（通过 `prevPeriodDistribution` / `activeComparisonMap` 计算上周期环比）；`SimpleBarChart` 支持点击柱体气泡提示与分类下钻（`CategoryRecordsScreen`）。
- **`.xls` 导入**：`XlsImporter` 使用 Apache POI `HSSFWorkbook` 解析表头并按「子分类精确 → 一级分类精确 → 同收支类型兜底 → 任意分类」匹配。整份文件的账单与变更日志共同提交，提交后安排待发送任务。`app/build.gradle.kts` 中的 `pickFirsts += "/META-INF/services/**"` 保障 R8 后 POI ServiceLoader 正常加载。
- **默认类别**：`DefaultCategories.kt` 在数据库分类为空时初始化 10 个支出父分类（出行交通、购物消费、健康医疗、居家生活、其他、食品餐饮、送礼人情、文化教育、休闲娱乐、快递）与 1 个收入父分类（收入）及其预设子分类与 `prompts`。

### 6.5 应用内更新与 GitHub 发布

- `LedgerApplication` 在进程每次进入前台时触发一次检查，和「关于 → 检查更新」共用 `LedgerUpdateManager`。自动检查异步执行，在本次进程运行期间同一版本只自动提示一次。
- `LedgerUpdateClient` 读取 GitHub 的公开正式版，用 `update.json` 的 `versionCode` 判断升级。安装包下载到应用私有缓存，核对大小、SHA-256、包名、版本号和当前 APK 的签名证书后，通过 `FileProvider` 交给 Android 安装界面。用户明确触发下载和安装。
- `.github/workflows/android.yml` 构建与测试 PR 和 master。正式标签构建签名包、验证标签和 APK 版本一致、为 Release 草稿生成更新元数据。签名凭据配置和发布步骤见 [README.md](README.md#应用更新与发布)。
