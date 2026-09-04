package com.github.xs93.wan.main.viewmodel

import androidx.lifecycle.ViewModel
import com.github.xs93.wan.router.di.EntryProviderBuilder
import com.github.xs93.wan.router.nav.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description 聚合各业务模块贡献的应用级路由 Entry 与应用导航器
 */
@HiltViewModel
class AppViewModel @Inject constructor(
    val screenEntryBuilders: Set<@JvmSuppressWildcards EntryProviderBuilder>,
    val appNavigator: AppNavigator,
) : ViewModel()