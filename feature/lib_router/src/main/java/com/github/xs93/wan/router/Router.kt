package com.github.xs93.wan.router

import androidx.navigation3.runtime.NavKey
import com.github.xs93.wan.router.nav.SingleTopRoute
import kotlinx.serialization.Serializable

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:18
 * @description Navigation3 导航
 *
 */
sealed interface AppRoute : NavKey {
    /**
     * 启动页路由
     */
    @Serializable
    data object StartRoute : AppRoute, SingleTopRoute

    /**
     * 首页路由。单例界面: 重复导航 (如深链/推送直达) 时复用栈中实例, 不新建
     */
    @Serializable
    data object MainRoute : AppRoute, SingleTopRoute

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