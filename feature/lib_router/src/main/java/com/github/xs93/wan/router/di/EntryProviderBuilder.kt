package com.github.xs93.wan.router.di

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * 路由 Entry 安装器, 各业务模块通过 Hilt `@IntoSet` 贡献自己的路由 Entry,
 * 宿主 (module_main) 聚合后统一构建 NavDisplay 的 entryProvider, 实现模块间解耦
 */
typealias EntryProviderBuilder = EntryProviderScope<NavKey>.() -> Unit