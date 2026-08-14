package com.github.xs93.wan.main.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.github.xs93.compose.theme.AppTheme
import com.github.xs93.wan.main.navigation.TabNavigatorImpl
import com.github.xs93.wan.main.viewmodel.AppViewModel
import com.github.xs93.wan.router.AppNavigator
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.EntryProviderInstaller
import com.github.xs93.wan.router.LocalAppNavigator
import com.github.xs93.wan.router.LocalTabNavigator
import com.github.xs93.wan.router.handleMainTabDeepLink

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:26
 * @description 应用导航宿主, 业务模块的路由 Entry 通过 Hilt 注入聚合, 宿主仅依赖 router 模块的路由定义;
 * 导航能力通过 [com.github.xs93.wan.main.di.NavigationModule] (Hilt 单例) 与 [LocalAppNavigator] 暴露给业务模块
 *
 */

/**
 * 有状态的宿主入口: 依赖由 [AppViewModel] 装配 (默认 hiltViewModel(), 调用方零装配)。
 * 预览/测试请使用不依赖 ViewModel 的 [AppNavHostContent]
 */
@Composable
fun AppNavHost(
    splashDismissed: Boolean = true,
    viewModel: AppViewModel = hiltViewModel(),
) {
    AppNavHostContent(
        splashDismissed = splashDismissed,
        entryInstallers = viewModel.entryInstallers,
        appNavigator = viewModel.appNavigator,
        tabNavigator = viewModel.tabNavigator
    )
}

/**
 * 无 ViewModel 依赖的宿主内容。
 * 导航器不提供默认值: 默认新实例会与 Hilt 单例失联, 忘传参时导航静默失效, 必须显式传入
 */
@Composable
fun AppNavHostContent(
    appNavigator: AppNavigator,
    tabNavigator: TabNavigatorImpl,
    splashDismissed: Boolean = true,
    entryInstallers: Set<EntryProviderInstaller> = emptySet(),
) {

    val backStack = rememberNavBackStack(AppRoute.StartRoute)
    // 返回栈挂到导航器单例上, 业务模块由此获得主动跳转能力
    DisposableEffect(appNavigator, backStack) {
        appNavigator.attachAppNavigator(backStack)
        onDispose { appNavigator.detachAppNavigator() }
    }

    // 业务模块贡献的 Tab Entry 聚合为内容 Provider, 供 MainScreen 的 Pager 解析各 Tab 页面
    val tabEntryProvider = remember(entryInstallers) {
        entryProvider(fallback = { key -> NavEntry(key) {} }) {
            entryInstallers.forEach { installer -> installer() }
        }
    }

    CompositionLocalProvider(
        LocalAppNavigator provides appNavigator,
        LocalTabNavigator provides tabNavigator
    ) {
        NavDisplay(
            backStack = backStack,
            entryProvider = entryProvider {
                entry<AppRoute.StartRoute> {
                    StartScreen(splashDismissed = splashDismissed) { selectedTabIndex ->
                        // 与深链/推送同一入口: 先写 Tab 意图再导航, 保证 MainScreen 首次组合即命中目标 Tab
                        handleMainTabDeepLink(appNavigator, tabNavigator, selectedTabIndex)
                    }
                }
                entry<AppRoute.MainRoute> {
                    MainScreen(tabEntryProvider, tabNavigator)
                }
                // 业务模块路由一并注册进 NavDisplay, 支持跨模块页面跳转
                entryInstallers.forEach { installer -> installer() }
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
                tabNavigator = remember { TabNavigatorImpl() }
            )
        }
    }
}
