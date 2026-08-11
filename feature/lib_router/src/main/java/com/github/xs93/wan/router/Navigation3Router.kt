package com.github.xs93.wan.router

import androidx.navigation3.runtime.NavKey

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
data object StartRoute : NavKey

/**
 * 首页路由
 * @param selectedTabIndex 显示指定进入主页需要选中的tabIndex
 */
data class MainRoute(val selectedTabIndex: Int? = null) : NavKey