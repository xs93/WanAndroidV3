package com.github.xs93.wan.router

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * 标记接口: 栈中最多保留一个实例的路由 (如主页)。
 * 重复导航时回到已存在的实例 (弹出其上页面), 而非新建入栈, 保证界面身份唯一
 */
interface SingleTopRoute : NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/13 18:11
 * @description 返回栈导航器
 *
 */
@Stable
class BackstackNavigator(
    val stackId: String,
    private val navBackStack: NavBackStack<NavKey>
) {

    /**
     * 获取只读的导航栈列表
     */
    val backstackList: List<NavKey> get() = navBackStack

    /**
     * 导航到指定路由。
     * 单例路由 ([SingleTopRoute] 显式标记, 或以 data object 实现而天然单例) 已在栈中时,
     * 回到已存在的实例 (弹出其上页面), 保证栈中不会出现两个相同的 data object 路由
     */
    fun navigateTo(targetRoute: NavKey) {
        val currentRoute = navBackStack.lastOrNull()
        if (currentRoute == targetRoute) return
        if ((targetRoute is SingleTopRoute || targetRoute.isDataObjectRoute()) &&
            navBackStack.contains(targetRoute)
        ) {
            popTo(targetRoute)
        } else {
            navBackStack.add(targetRoute)
        }
    }

    /**
     * 回退当前页面
     */
    fun pop(): Boolean {
        return if (navBackStack.size > 1) {
            navBackStack.removeAt(navBackStack.lastIndex)
            true
        } else {
            false
        }
    }

    /**
     * 回退到指定路由
     */
    fun popTo(targetRoute: NavKey) {
        val index = navBackStack.indexOf(targetRoute)
        if (index != -1) {
            while (navBackStack.size > index + 1) {
                navBackStack.removeAt(navBackStack.lastIndex)
            }
        }
    }
}

/**
 * data object 判定兜底: Kotlin object/data object 编译后带有静态 INSTANCE 字段且非空。
 * 结果按 Class 缓存, 避免每次导航都反射
 */
private val dataObjectRouteCache = mutableMapOf<Class<*>, Boolean>()

private fun NavKey.isDataObjectRoute(): Boolean {
    return dataObjectRouteCache.getOrPut(javaClass) {
        try {
            javaClass.getDeclaredField("INSTANCE").get(null) != null
        } catch (e: Exception) {
            false
        }
    }
}