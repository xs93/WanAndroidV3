package com.github.xs93.wan.router

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/13 20:00
 * @description Main Tab 状态
 * 
 */

@Stable
class MainTabState(initialTab: Int = 0) {
    var currentTab by mutableIntStateOf(initialTab)
}

val LocalMainTabsState = staticCompositionLocalOf<MainTabState> {
    error("No MainTabsState provided")
}