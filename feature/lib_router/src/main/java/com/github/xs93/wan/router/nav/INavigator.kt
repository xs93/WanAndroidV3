package com.github.xs93.wan.router.nav

import androidx.navigation3.runtime.NavKey

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/17 10:53
 * @description 定义导航器能力契约 (INavigator) 与单实例路由标记 (SingleTopRoute)。
 * 基于 Navigation3 的 NavKey 抽象出对回退栈的操作, 供上层通过接口调用而非直接持有回退栈。
 */


/**
 * 标记接口: 栈中最多保留一个实例的路由 (如主页)。
 * 重复导航时回到已存在的实例 (弹出其上页面), 而非新建入栈, 保证界面身份唯一。
 */
interface SingleTopRoute : NavKey

/**
 * 导航器接口: 定义对单个回退栈的基本操作。
 * 屏蔽 NavBackStack 的实现细节, 是 AppNavigator 管理多栈时的统一操作单元。
 */
interface INavigator {

    /**
     * 导航到指定路由。
     * 若目标路由已存在且属于单实例路由 (SingleTopRoute 或 data object), 则回退到该实例而非重复入栈。

     * @param targetRoute 目标路由
     */
    fun navigationTo(targetRoute: NavKey)

    /**
     * 清空当前栈并导航到新路由 (典型场景: Start 页启动 Main 页, Start 出栈不可返回)。
     * 新路由先入栈再移除其下所有页面, 保证整个过程中栈不为空。

     * @param targetRoute 目标路由
     */
    fun clearAndNavigateTo(targetRoute: NavKey)

    /**
     * 回退当前页面 (移除栈顶路由)。
     *
     * @return true 成功出栈; false 栈中仅剩根路由, 无可回退页面
     */
    fun pop(): Boolean


    /**
     * 回退到指定路由
     *
     * @param inclusive true 时目标路由自身也一并出栈; false 时保留目标路由。
     * 注意: 栈至少保留一个根路由, inclusive 为 true 且目标是根路由时, 根路由仍会保留
     * @return true 目标在栈中且已弹出其上页面; false 目标不在栈中, 栈保持不变
     */
    fun popTo(targetRoute: NavKey, inclusive: Boolean = false): Boolean
}