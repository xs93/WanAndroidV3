package com.github.xs93.wan.main.viewmodel

import androidx.lifecycle.ViewModel
import com.github.xs93.wan.main.navigation.TabNavigatorImpl
import com.github.xs93.wan.router.AppNavigator
import com.github.xs93.wan.router.EntryProviderInstaller
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description 聚合各业务模块通过 Hilt 贡献的路由 Entry 安装器与应用导航器, 宿主不直接依赖业务模块
 */
@HiltViewModel
class AppViewModel @Inject constructor(
    val entryInstallers: Set<@JvmSuppressWildcards EntryProviderInstaller>,
    val appNavigator: AppNavigator,
    val tabNavigator: TabNavigatorImpl,
) : ViewModel()