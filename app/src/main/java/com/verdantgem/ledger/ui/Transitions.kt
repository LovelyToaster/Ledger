package com.verdantgem.ledger.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.navigation.NavBackStackEntry

/**
 * M3 Shared Axis X 风格转场：
 * - 小位移（1/4 屏）+ 快速淡入淡出，替代旧的全屏滑动
 * - 时长收敛为 300ms，淡入延迟 90ms 形成 fade-through 效果
 */
object AppTransitions {
    private val mainRoutes = listOf("dashboard", "statistics", "about")

    private const val DURATION = 300
    private const val FADE_IN = 210
    private const val FADE_IN_DELAY = 90
    private const val FADE_OUT = 150

    private fun slideIn(offsetFactor: Int) =
        slideInHorizontally(tween(DURATION, easing = FastOutSlowInEasing)) { it / 4 * offsetFactor } +
            fadeIn(tween(FADE_IN, delayMillis = FADE_IN_DELAY))

    private fun slideOut(offsetFactor: Int) =
        slideOutHorizontally(tween(DURATION, easing = FastOutSlowInEasing)) { it / 4 * offsetFactor } +
            fadeOut(tween(FADE_OUT))

    fun enterTransition(initialState: NavBackStackEntry, targetState: NavBackStackEntry): EnterTransition {
        val initialIndex = mainRoutes.indexOf(initialState.destination.route)
        val targetIndex = mainRoutes.indexOf(targetState.destination.route)

        return if (initialIndex != -1 && targetIndex != -1) {
            // 主标签页切换：按索引方向小位移滑入
            if (targetIndex > initialIndex) slideIn(1) else slideIn(-1)
        } else {
            // 进入子页面：从右小位移滑入
            slideIn(1)
        }
    }

    fun exitTransition(initialState: NavBackStackEntry, targetState: NavBackStackEntry): ExitTransition {
        val initialIndex = mainRoutes.indexOf(initialState.destination.route)
        val targetIndex = mainRoutes.indexOf(targetState.destination.route)

        return if (initialIndex != -1 && targetIndex != -1) {
            // 主标签页切换：反向小位移滑出
            if (targetIndex > initialIndex) slideOut(-1) else slideOut(1)
        } else {
            // 离开主页进入子页：主页向左轻微偏移退出
            slideOut(-1)
        }
    }

    fun popEnterTransition(): EnterTransition {
        // 返回时：从左小位移滑入
        return slideIn(-1)
    }

    fun popExitTransition(): ExitTransition {
        // 退出子页时：向右小位移滑出
        return slideOut(1)
    }
}
