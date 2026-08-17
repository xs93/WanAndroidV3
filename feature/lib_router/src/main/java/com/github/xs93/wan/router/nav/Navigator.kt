package com.github.xs93.wan.router.nav

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/17 10:58
 * @description INavigator 的默认实现, 直接操作单个 NavBackStack。
 * 在通用入栈逻辑中额外处理单实例路由 (SingleTopRoute / data object), 避免重复入栈。
 */
@Stable
class Navigator(private val navBackStack: NavBackStack<NavKey>) : INavigator {

    /**
     * 导航到指定路由。
     * 处理顺序: 目标等于当前路由 → 忽略; 目标是单实例路由且已在栈中 → 回退到该实例; 否则 → 入栈。
     */
    override fun navigationTo(targetRoute: NavKey) {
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
     * 清空当前栈并导航到新路由。
     * 先将目标路由入栈, 再从头移除其下所有页面, 最终栈中仅剩目标路由。
     */
    override fun clearAndNavigateTo(targetRoute: NavKey) {
        if (navBackStack.size == 1 && navBackStack.lastOrNull() == targetRoute) return
        navBackStack.add(targetRoute)
        while (navBackStack.size > 1) {
            navBackStack.removeAt(0)
        }
    }

    /**
     * 回退当前页面 (移除栈顶)。
     * 栈中仅剩根路由时不执行回退。
     */
    override fun pop(): Boolean {
        return if (navBackStack.size > 1) {
            navBackStack.removeAt(navBackStack.lastIndex)
            true
        } else {
            false
        }
    }

    /**
     * 回退到指定路由。
     * inclusive 为 true 时目标路由自身也一并出栈 (但根路由始终保留, 见 keepSize 下限为 1)。
     */
    override fun popTo(targetRoute: NavKey, inclusive: Boolean): Boolean {
        val index = navBackStack.indexOf(targetRoute)
        if (index == -1) return false
        val keepSize = if (inclusive) index.coerceAtLeast(1) else index + 1
        while (navBackStack.size > keepSize) {
            navBackStack.removeAt(navBackStack.lastIndex)
        }
        return true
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
}