package com.github.xs93.wan.router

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
 * 启动页路由
 */
@Serializable
data object StartRoute : NavKey

/**
 * 首页路由
 * @param selectedTabIndex 显示指定进入主页需要选中的tabIndex
 */
@Serializable
data class MainRoute(val selectedTabIndex: Int? = null) : NavKey

@Serializable
sealed class MainTabRoute : NavKey {
    /**
     * 首页底部 Tab 路由
     */
    data object HomeTabRoute : MainTabRoute()

    /**
     * 导航底部 Tab 路由
     */
    data object NavigatorTabRoute : MainTabRoute()

    /**
     * 分类底部 Tab 路由
     */
    data object ClassifyTabRoute : MainTabRoute()

    /**
     * 我的底部 Tab 路由
     */
    data object MineTabRoute : MainTabRoute()
}