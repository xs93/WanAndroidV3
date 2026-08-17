package com.github.xs93.wan.router.nav

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/17 11:04
 * @description 应用级导航器: 以 stackId 为键管理多个 INavigator (回退栈)。
 * 内置一个固定 ID (APP_STACK_ID) 的 App 栈, 并提供 attach/detach/导航等便捷方法。
 * 通过 LocalAppNavigator 注入到 Composition 中供各模块获取。
 */
@Stable
class AppNavigator {

    companion object {
        /** 内置 App 主栈的固定标识 */
        private const val APP_STACK_ID = "mainStackId"
    }

    /** 已挂载的导航器集合, 键为回退栈唯一标识 */
    private val _backstackNavigators = mutableMapOf<String, INavigator>()

    /** 挂载一个导航器, 使其可通过 [getNavigator] 获取 */
    fun attach(stackId: String, navigator: INavigator) {
        _backstackNavigators[stackId] = navigator
    }

    /** 卸载指定栈的导航器 */
    fun detach(stackId: String) {
        _backstackNavigators.remove(stackId)
    }

    /** 判断指定栈的导航器是否已挂载 */
    fun isAttached(stackId: String): Boolean {
        return _backstackNavigators.containsKey(stackId)
    }

    /** 获取指定栈的导航器, 未挂载时抛出 IllegalStateException */
    fun getNavigator(stackId: String): INavigator {
        return checkNotNull(_backstackNavigators[stackId]) { "$stackId Navigator has not been attached!" }
    }

    /** 用给定回退栈创建并挂载 App 主栈导航器 */
    fun attachAppNavigator(navBackStack: NavBackStack<NavKey>) {
        attach(APP_STACK_ID, Navigator(navBackStack))
    }

    /** 卸载 App 主栈导航器 */
    fun detachAppNavigator() {
        detach(APP_STACK_ID)
    }

    /** 判断 App 主栈导航器是否已挂载 */
    fun isAppStackAttached(): Boolean {
        return isAttached(APP_STACK_ID)
    }

    /** 获取 App 主栈导航器, 未挂载时抛出 IllegalStateException */
    fun getAppNavigator(): INavigator {
        return getNavigator(APP_STACK_ID)
    }

    /** 导航到指定路由 (作用于 App 主栈) */
    fun appNavigateTo(targetRoute: NavKey) {
        getAppNavigator().navigationTo(targetRoute)
    }

    /**
     * 清空 App 栈并导航到新路由 (典型场景: Start 页启动 Main 页, Start 出栈不可返回)
     */
    fun appClearAndNavigateTo(targetRoute: NavKey) {
        getAppNavigator().clearAndNavigateTo(targetRoute)
    }

    /** 回退 App 主栈当前页面 */
    fun appPop() {
        getAppNavigator().pop()
    }

    /**
     * 回退到指定路由
     *
     * @param inclusive true 时目标路由自身也一并出栈; false 时保留目标路由
     * @return true 目标在栈中且已弹出其上页面; false 目标不在栈中, 栈保持不变
     */
    fun appPopTo(targetRoute: NavKey, inclusive: Boolean = false): Boolean {
        return getAppNavigator().popTo(targetRoute, inclusive)
    }
}

/**
 * AppNavigator 的 CompositionLocal, 用于在 Composition 中获取应用级导航器。
 * 未通过 CompositionLocalProvider 提供时取值会抛出 IllegalStateException。
 */
val LocalAppNavigator = staticCompositionLocalOf<AppNavigator> {
    error("AppNavigator has not been provided!")
}