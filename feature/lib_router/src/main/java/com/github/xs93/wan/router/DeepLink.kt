package com.github.xs93.wan.router

import com.github.xs93.wan.router.nav.AppNavigator

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/14 10:05
 * @description 深链/推送直达主页指定 Tab 的统一入口, 推送点击、scheme 跳转、桌面 shortcut 均收口于此
 *
 * 拆解为两个正交动作:
 * 1. 命令: tab 参数写入 [TabNavigator] 缓冲通道, 宿主 (MainScreen) 就绪后消费
 * 2. 导航: 确保 MainRoute 可见; 它是 [SingleTopRoute], 已在栈中则复用不新建
 *
 * 注意顺序: 先写意图再导航, 宿主首次组合即可读到缓冲意图, 避免先显示默认 Tab 再跳动
 *
 * 冷启动时 backStack 尚未 attach 到 [AppNavigator], 跳过导航动作;
 * 启动流程本身会经 StartRoute 进入 MainRoute, 届时缓冲的 Tab 意图会被正常消费
 *
 * @param tabIndex 目标 Tab 下标
 */
fun handleMainTabDeepLink(appNavigator: AppNavigator, tabNavigator: TabNavigator, tabIndex: Int) {
    tabNavigator.requestTab(tabIndex)
    if (appNavigator.isAppStackAttached()) {
        appNavigator.appClearAndNavigateTo(AppRoute.MainRoute)
    }
}