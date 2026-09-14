package com.github.xs93.wan.main.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.main.viewmodel.AppViewModel
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.di.EntryProviderBuilder
import com.github.xs93.wan.router.nav.AppNavigator
import com.github.xs93.wan.router.nav.LocalAppNavigator

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:26
 * @description 应用导航宿主, 业务模块的路由 Entry 通过 Hilt 注入聚合, 宿主仅依赖 router 模块的路由定义;
 */

/**
 * 有状态的宿主入口: App 级依赖由 [AppViewModel] 装配 (默认 hiltViewModel(), 调用方零装配)。
 * 预览/测试请使用不依赖 ViewModel 的 [AppNavHostContent]
 */
@Composable
fun AppNavHost(
    splashDismissed: Boolean = true,
    viewModel: AppViewModel = hiltViewModel(),
) {
    AppNavHostContent(
        appNavigator = viewModel.appNavigator,
        splashDismissed = splashDismissed,
        screenEntryProviderBuilders = viewModel.screenEntryBuilders,
    )
}

/**
 * 无 ViewModel 依赖的宿主内容。
 * 导航器不提供默认值: 默认新实例会与 Hilt 单例失联, 忘传参时导航静默失效, 必须显式传入
 */
@Composable
fun AppNavHostContent(
    appNavigator: AppNavigator,
    splashDismissed: Boolean = true,
    screenEntryProviderBuilders: Set<EntryProviderBuilder> = emptySet(),
) {

    val backStack = rememberNavBackStack(AppRoute.StartRoute)
    // 返回栈挂到导航器单例上, 业务模块由此获得主动跳转能力
    DisposableEffect(appNavigator, backStack) {
        appNavigator.attachAppNavigator(backStack)
        onDispose { appNavigator.detachAppNavigator() }
    }

    CompositionLocalProvider(LocalAppNavigator provides appNavigator) {
        NavDisplay(
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            transitionSpec = {
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            },
            popTransitionSpec = {
                slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
            },
            predictivePopTransitionSpec = {
                slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
            },
            entryProvider = entryProvider {
                entry<AppRoute.StartRoute> {
                    StartScreen(splashDismissed = splashDismissed) {
                        appNavigator.appClearAndNavigateTo(AppRoute.MainRoute)
                    }
                }
                entry<AppRoute.MainRoute> {
                    MainScreen()
                }
                // 业务模块路由一并注册进 NavDisplay, 支持跨模块页面跳转
                screenEntryProviderBuilders.forEach { builder -> builder() }
            })
    }
}

@Preview
@Composable
fun AppNavHostPreview() {
    AppTheme {
        val dispatcherOwner = rememberNavigationEventDispatcherOwner(parent = null)
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides dispatcherOwner) {
            AppNavHostContent(
                appNavigator = remember { AppNavigator() },
            )
        }
    }
}