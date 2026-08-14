package com.github.xs93.wan.router

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/13 18:21
 * @description App界面导航器
 * 
 */
@Stable
class AppNavigator {

    companion object {
        private const val APP_STACK_ID = "mainStackId"
    }

    private val _backstackNavigators = mutableMapOf<String, BackstackNavigator>()
    val backstackNavigators: Map<String, BackstackNavigator> = _backstackNavigators

    fun attach(stackId: String, navBackStack: NavBackStack<NavKey>) {
        _backstackNavigators[stackId] = BackstackNavigator(stackId, navBackStack)
    }

    fun detach(stackId: String) {
        _backstackNavigators.remove(stackId)
    }

    fun isAttached(stackId: String): Boolean {
        return _backstackNavigators.containsKey(stackId)
    }

    fun getNavigator(stackId: String): BackstackNavigator {
        return checkNotNull(_backstackNavigators[stackId]) { "$stackId Navigator has not been attached!" }
    }

    fun attachAppNavigator(navBackStack: NavBackStack<NavKey>) {
        attach(APP_STACK_ID, navBackStack)
    }

    fun detachAppNavigator() {
        detach(APP_STACK_ID)
    }

    fun isAppStackAttached(): Boolean {
        return isAttached(APP_STACK_ID)
    }

    fun getAppNavigator(): BackstackNavigator {
        return getNavigator(APP_STACK_ID)
    }

    fun appNavigateTo(targetRoute: NavKey) {
        getAppNavigator().navigateTo(targetRoute)
    }

    fun appPop() {
        getAppNavigator().pop()
    }

    fun appPopTo(targetRoute: NavKey) {
        getAppNavigator().popTo(targetRoute)
    }
}

val LocalAppNavigator = staticCompositionLocalOf<AppNavigator> {
    error("AppNavigator has not been provided!")
}