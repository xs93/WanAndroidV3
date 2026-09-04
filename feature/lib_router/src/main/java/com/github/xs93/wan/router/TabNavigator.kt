package com.github.xs93.wan.router

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.StateFlow

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/14 10:00
 * @description 主页 Tab 导航抽象, 定义在 router 层供业务模块面向接口编程;
 * 实现由宿主模块 (module_main) 以 Hilt 单例提供
 *
 * 读写分离设计:
 * - [requestTab] 是命令入口 (祈使语义: "选择第 N 个 Tab"), 宿主未就绪时意图会被缓冲, 就绪后执行
 * - [currentTab] 是只读状态出口 (陈述语义: "当前选中第 N 个 Tab"), 外部无法直接篡改
 *
 */

interface TabNavigator {

    /**
     * 当前实际选中的 Tab 下标 (由宿主在选择变化后回写)
     */
    val currentTab: StateFlow<Int>

    /**
     * 请求切换到指定 Tab。宿主未组合时意图缓存在单例中, 宿主就绪后消费执行;
     * 重复请求自动收敛为最新目标
     *
     * @param index 目标 Tab 下标, 越界值由宿主消费时收敛
     */
    fun requestTab(index: Int)
}

val LocalTabNavigator = staticCompositionLocalOf<TabNavigator> {
    error("TabNavigator has not been provided!")
}
