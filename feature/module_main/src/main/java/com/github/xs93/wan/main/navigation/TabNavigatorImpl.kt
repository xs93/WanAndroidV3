package com.github.xs93.wan.main.navigation

import com.github.xs93.wan.router.TabNavigator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/14 10:10
 * @description [TabNavigator] 的宿主侧实现, Hilt 单例。
 *
 * 两条流均为单向, 不构成回环:
 * - 命令流: 外部 -> [pendingTab] 缓冲 -> MainScreen 消费后更新选中 Tab
 * - 状态流: Tab 选择变化 -> [reportSelected] 回写 -> 外部只读
 *
 * 单例级缓冲保证: 宿主未组合 (冷启动/深链先到) 时意图不丢失, 宿主就绪后消费;
 * replay=1 语义下重复请求自动收敛为最新目标
 *
 */
@Singleton
class TabNavigatorImpl @Inject constructor() : TabNavigator {

    /**
     * 缓冲的"目标 Tab"意图, null 表示无待处理请求
     */
    private val pendingTab = MutableStateFlow<Int?>(null)

    private val _currentTab = MutableStateFlow(0)
    override val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    /**
     * 宿主首次组合时的起始 Tab: 优先取未消费的缓冲意图, 否则取当前选中 Tab。
     * 供 MainScreen 的可保存选中状态初始化使用, 避免先显示默认 Tab 再跳动。
     * 读取即消费缓冲 (getAndUpdate 置空), 起始选择已由 MainScreen 初始化承担,
     * 无需再经 [pendingRequests] 二次发射
     */
    val initialTab: Int
        get() = pendingTab.getAndUpdate { null } ?: _currentTab.value

    override fun requestTab(index: Int) {
        pendingTab.value = index
    }

    /**
     * 宿主 (MainScreen) 组合后订阅的待执行意图流, 消费即清除缓冲, 杜绝意图驻留。
     * compareAndSet 保证只清除已被消费的那一份意图: 消费期间到达的新请求不会被误清
     */
    fun pendingRequests(): Flow<Int> = pendingTab
        .filterNotNull()
        .onEach { pendingTab.compareAndSet(it, null) }

    /**
     * 宿主在 Tab 选择变化后回写当前 Tab
     */
    fun reportSelected(index: Int) {
        _currentTab.value = index
    }
}
