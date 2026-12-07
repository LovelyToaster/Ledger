package com.verdantgem.ledger
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.verdantgem.ledger.ui.screens.budget.BudgetEditScreen
import com.verdantgem.ledger.ui.screens.dashboard.DashboardScreen
import com.verdantgem.ledger.ui.screens.record.AddRecordScreen
import com.verdantgem.ledger.ui.screens.record.CategoryEditDetailScreen
import com.verdantgem.ledger.ui.screens.record.CategoryEditScreen
import com.verdantgem.ledger.ui.screens.record.RecordDetailScreen
import com.verdantgem.ledger.ui.screens.record.CategoryViewModel
import com.verdantgem.ledger.ui.screens.record.TagItem
import com.verdantgem.ledger.ui.screens.record.TagListScreen
import com.verdantgem.ledger.ui.screens.settings.SettingsViewModel
import com.verdantgem.ledger.ui.screens.settings.ThemeSettingScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.verdantgem.ledger.ui.theme.LedgerTheme
import com.verdantgem.ledger.ui.theme.ThemeMode
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixNavigationBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixNavigationItem
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.symbol.toImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import com.verdantgem.ledger.ui.AppTransitions
import com.verdantgem.ledger.ui.screens.statistics.CategoryRecordsScreen
import java.net.URLEncoder

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            // Miuix 0.9.4 的弹层使用 Navigation Event API；项目当前仍以
            // Activity BackHandler 为返回键入口，因此提供独立 root dispatcher。
            val navigationEventOwner = rememberNavigationEventDispatcherOwner(parent = null)
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides navigationEventOwner) {
                val settingsViewModel: SettingsViewModel = hiltViewModel()
                val categoryViewModel: CategoryViewModel = hiltViewModel()
                val themeMode by settingsViewModel.themeMode
                val categories by categoryViewModel.allCategories.collectAsState()

                LedgerTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomSlotPx = remember { mutableStateOf(0) }
                val selectedBottomRoute = remember { mutableStateOf("dashboard") }
                val pendingBottomRoute = remember { mutableStateOf<String?>(null) }
                val isQuickRecordOpen = remember { mutableStateOf(false) }
                val isStatisticsDatePickerOpen = remember { mutableStateOf(false) }
                val density = LocalDensity.current
                val showBottomBar = currentRoute in listOf("dashboard", "statistics", "about") &&
                    !isQuickRecordOpen.value &&
                    !isStatisticsDatePickerOpen.value

                LaunchedEffect(currentRoute) {
                    if (currentRoute in listOf("dashboard", "statistics", "about")) {
                        val pendingRoute = pendingBottomRoute.value
                        // popUpTo("dashboard") 切换 Tab 时会短暂经过 dashboard，
                        // 只有到达目标 Tab 后才同步选中态，避免按钮闪回总览。
                        if (pendingRoute == null || currentRoute == pendingRoute) {
                            selectedBottomRoute.value = currentRoute!!
                            pendingBottomRoute.value = null
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LedgerUiTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val bottomBarPadding = PaddingValues(
                            // 主页面离开到子页面时仍保留底栏占位，避免可滚动内容的
                            // bottom padding 突然变为 0，导致 scrollState 被夹回顶部。
                            bottom = with(density) { bottomSlotPx.value.toDp() }
                        )
                        val blurSupported = isRuntimeShaderSupported()
                        val backdropColor = LedgerUiTheme.colorScheme.background
                        val backdrop = rememberLayerBackdrop {
                            drawRect(backdropColor)
                            drawContent()
                        }
                        CompositionLocalProvider(
                            LocalLedgerGlassBackdrop provides if (blurSupported) backdrop else null,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (blurSupported) Modifier.layerBackdrop(backdrop) else Modifier),
                            ) {
                            NavHost(
                                modifier = Modifier.fillMaxSize(),
                                navController = navController,
                                startDestination = "dashboard",
                                enterTransition = { AppTransitions.enterTransition(initialState, targetState) },
                                exitTransition = { AppTransitions.exitTransition(initialState, targetState) },
                                popEnterTransition = { AppTransitions.popEnterTransition() },
                                popExitTransition = { AppTransitions.popExitTransition() }
                            ) {
                        composable("dashboard") { 
                            DashboardScreen(
                                onNavigateToAddRecord = { navController.navigate("add_record") },
                                onNavigateToRecordDetail = { recordId -> navController.navigate("record_detail/$recordId") },
                                onNavigateToBudget = { navController.navigate("budget_edit") },
                                innerPadding = bottomBarPadding,
                                onQuickRecordSheetChange = { isQuickRecordOpen.value = it }
                            ) 
                            }
                        composable(
                            "record_detail/{recordId}",
                            arguments = listOf(navArgument("recordId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L
                            RecordDetailScreen(
                                recordId = recordId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("add_record") {
                            AddRecordScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToCategoryEdit = {
                                    categoryViewModel.resetExpandState()
                                    navController.navigate("category_edit")
                                }
                            )
                        }
                        composable("category_edit") {
                            CategoryEditScreen(
                                onBack = { navController.popBackStack() },
                                categories = categories,
                                viewModel = categoryViewModel,
                                onAdd = { name, parent, income, icon -> categoryViewModel.addCategory(name, parent, income, icon) },
                                onNavigateToDetail = { id -> navController.navigate("category_edit_detail/$id") },
                                onDelete = { categoryViewModel.deleteCategory(it) },
                                onReset = { categoryViewModel.resetToDefault() }
                            )
                        }
                        composable(
                            "category_edit_detail/{categoryId}",
                            arguments = listOf(navArgument("categoryId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: return@composable
                            CategoryEditDetailScreen(
                                categoryId = categoryId,
                                viewModel = categoryViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToPrompts = { id -> navController.navigate("category_prompts/$id") },
                                onNavigateToBrands = { id -> navController.navigate("category_brands/$id") }
                            )
                        }
                        composable(
                            "category_prompts/{categoryId}",
                            arguments = listOf(navArgument("categoryId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: return@composable
                            val cat = categories.find { it.id == categoryId }
                            if (cat == null) {
                                navController.popBackStack()
                                return@composable
                            }
                            val prompts = cat.prompts.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            val promptItems = prompts.map { TagItem(id = it, label = it) }
                            TagListScreen(
                                title = "提示词管理",
                                subtitle = "输入关键词后点击添加按钮，快速记账时输入对应文字即可自动匹配到此分类",
                                placeholder = "如：可乐、汽水、早餐",
                                items = promptItems,
                                onAdd = { word -> categoryViewModel.addPrompt(categoryId, word) },
                                onDelete = { item -> categoryViewModel.removePrompt(categoryId, item.label) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "category_brands/{categoryId}",
                            arguments = listOf(navArgument("categoryId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: return@composable
                            // 使用 collectAsState 获取实时数据
                            val brandMappings by categoryViewModel.allBrandMappings.collectAsState()
                            val brandItems = brandMappings
                                .filter { it.categoryId == categoryId }
                                .map { mapping ->
                                    TagItem(
                                        id = mapping.id.toString(),
                                        label = mapping.brandName,
                                        subtitle = if (mapping.source == "default") "预置" else "用户"
                                    )
                                }
                            TagListScreen(
                                title = "关联品牌",
                                subtitle = "添加品牌后，快速记账时输入品牌名即可自动匹配到此分类",
                                placeholder = "如：星巴克、可口可乐",
                                items = brandItems,
                                onAdd = { brandName -> categoryViewModel.addBrandMapping(brandName, categoryId) },
                                onDelete = { item -> categoryViewModel.deleteBrandMapping(item.id.toLong()) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("statistics") { 
                                com.verdantgem.ledger.ui.screens.statistics.StatisticsScreen(
                                contentBottomPadding = bottomBarPadding.calculateBottomPadding(),
                                onDatePickerVisibilityChanged = { visible ->
                                    isStatisticsDatePickerOpen.value = visible
                                },
                                onNavigateToCategoryRecords = { name, isParent, start, end, isIncome ->
                                    val encodedName = URLEncoder.encode(name, "UTF-8")
                                    navController.navigate("category_records/$encodedName/$isParent/$start/$end/$isIncome")
                                }
                            )
                        }
                        composable("about") {
                            com.verdantgem.ledger.ui.screens.about.AboutScreen(
                                contentBottomPadding = bottomBarPadding.calculateBottomPadding(),
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("settings") {
                            com.verdantgem.ledger.ui.screens.settings.SettingsScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToWebDav = { navController.navigate("webdav_config") },
                                onNavigateToTheme = { navController.navigate("theme_setting") },
                                onNavigateToImportExport = { navController.navigate("import_export") },
                                onNavigateToDatabaseHealth = { navController.navigate("database_health") },
                                themeMode = themeMode
                            )
                        }
                        composable("theme_setting") {
                            ThemeSettingScreen(
                                onBack = { navController.popBackStack() },
                                currentMode = themeMode,
                                onModeChange = { settingsViewModel.setThemeMode(it) }
                            )
                        }
                        composable("webdav_config") {
                            com.verdantgem.ledger.ui.screens.settings.WebDavConfigScreen(
                                onBack = { navController.popBackStack() },
                                settingsViewModel = settingsViewModel
                            )
                        }
                        composable("import_export") {
                            com.verdantgem.ledger.ui.screens.settings.ImportExportScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("database_health") {
                            com.verdantgem.ledger.ui.screens.settings.DatabaseHealthScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("budget_edit") {
                            BudgetEditScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "category_records/{categoryName}/{isParent}/{startTime}/{endTime}/{isIncome}",
                            arguments = listOf(
                                navArgument("categoryName") { type = NavType.StringType },
                                navArgument("isParent") { type = NavType.BoolType },
                                navArgument("startTime") { type = NavType.LongType },
                                navArgument("endTime") { type = NavType.LongType },
                                navArgument("isIncome") { type = NavType.BoolType }
                            )
                        ) {
                            CategoryRecordsScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToRecordDetail = { recordId ->
                                    navController.navigate("record_detail/$recordId")
                                }
                            )
                            }
                        }
                        }

                        }

                        AnimatedVisibility(
                            visible = showBottomBar,
                            modifier = Modifier.align(Alignment.BottomCenter),
                            enter = fadeIn(animationSpec = tween(180)) +
                                slideInVertically(
                                    animationSpec = tween(240),
                                    initialOffsetY = { it }
                                ),
                            exit = fadeOut(animationSpec = tween(140)) +
                                slideOutVertically(
                                    animationSpec = tween(220),
                                    targetOffsetY = { it }
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onSizeChanged { bottomSlotPx.value = it.height }
                            ) {
                                BottomNavigationBar(
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                    currentRoute = selectedBottomRoute.value,
                                    backdrop = if (blurSupported) backdrop else null,
                                    onNavigate = { route ->
                                        if (route != selectedBottomRoute.value) {
                                            selectedBottomRoute.value = route
                                            pendingBottomRoute.value = route
                                            navController.navigate(route) {
                                                popUpTo("dashboard") { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    modifier: Modifier = Modifier,
    currentRoute: String?,
    backdrop: LayerBackdrop?,
    onNavigate: (String) -> Unit
) {
    val homeIcon = remember { MiuixIcons.Symbol.HomeScreen.toImageVector() }
    val infoIcon = remember { MiuixIcons.Symbol.Info.toImageVector() }
    LedgerMiuixNavigationBar(
        modifier = modifier,
        selectedIndex = when (currentRoute) {
            "statistics" -> 1
            "about" -> 2
            else -> 0
        },
        itemCount = 3,
        backdrop = backdrop,
    ) {
        LedgerMiuixNavigationItem(
            icon = homeIcon,
            label = "总览",
            selected = currentRoute == "dashboard",
            onClick = { onNavigate("dashboard") },
        )
        LedgerMiuixNavigationItem(
            // Miuix's extended set has list/report glyphs but no chart glyph;
            // the project already includes Material's extended icon set, so use
            // its semantic bar-chart icon instead of a misleading list icon.
            icon = Icons.Filled.BarChart,
            label = "统计",
            selected = currentRoute == "statistics",
            onClick = { onNavigate("statistics") },
        )
        LedgerMiuixNavigationItem(
            icon = infoIcon,
            label = "关于",
            selected = currentRoute == "about",
            onClick = { onNavigate("about") },
        )
    }
}
