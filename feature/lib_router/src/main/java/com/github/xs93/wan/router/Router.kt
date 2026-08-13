package com.github.xs93.wan.router

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:18
 * @description Navigation3 导航
 *
 */

/**
 * 路由 Entry 安装器, 各业务模块通过 Hilt `@IntoSet` 贡献自己的路由 Entry,
 * 宿主 (module_main) 聚合后统一构建 NavDisplay 的 entryProvider, 实现模块间解耦
 */
typealias EntryProviderInstaller = EntryProviderScope<NavKey>.() -> Unit


sealed interface AppRoute : NavKey {
    /**
     * 启动页路由
     */
    @Serializable
    data object StartRoute : AppRoute

    /**
     * 首页路由
     */
    @Serializable
    data object MainRoute : AppRoute

    /**
     * 首页Tab Route
     */
    sealed interface MainTabRoute : AppRoute {
        @Serializable
        data object HomeTabRoute : MainTabRoute

        @Serializable
        data object NavigatorTabRoute : MainTabRoute

        @Serializable
        data object ClassifyTabRoute : MainTabRoute

        @Serializable
        data object MineTabRoute : MainTabRoute
    }
}