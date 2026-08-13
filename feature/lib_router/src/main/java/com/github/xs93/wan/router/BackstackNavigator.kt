package com.github.xs93.wan.router

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/13 18:11
 * @description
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
     * 导航到指定路由
     */
    fun navigateTo(targetRoute: NavKey) {
        val currentRoute = navBackStack.lastOrNull()
        if (currentRoute == targetRoute) return
        if (targetRoute.isSingleRoute()) {
            if (navBackStack.contains(targetRoute)) {
                popTo(targetRoute)
            } else {
                navBackStack.add(targetRoute)
            }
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

private fun NavKey.isSingleRoute(): Boolean {
    return try {
        val field = this.javaClass.getDeclaredField("INSTANCE")
        field.get(null) == null
    } catch (e: Exception) {
        false
    }
}