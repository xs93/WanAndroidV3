package com.github.xs93.wan.router.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/17
 * @description 路由 Entry 相关的多重绑定声明, 防止 Hilt 在没有任何模块贡献 Entry 时报 MissingBinding 错误
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NavEntryModule {

    /**
     * 声明基础 Screen 路由 Entry 的 Set
     */
    @Multibinds
    abstract fun multiBindEntryProviderBuilders(): Set<@JvmSuppressWildcards EntryProviderBuilder>

    /**
     * 声明主页 Tab 路由 Entry 的 Set
     */
    @MainTab
    @Multibinds
    abstract fun multiBindMainTabEntryProviderBuilders(): Set<@JvmSuppressWildcards EntryProviderBuilder>
}