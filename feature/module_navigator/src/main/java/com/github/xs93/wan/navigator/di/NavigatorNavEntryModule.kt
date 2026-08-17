package com.github.xs93.wan.navigator.di

import com.github.xs93.wan.navigator.compose.NavigatorScreen
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.di.EntryProviderBuilder
import com.github.xs93.wan.router.di.MainTab
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description Navigator 模块路由 Entry 贡献
 */
@Module
@InstallIn(SingletonComponent::class)
object NavigatorNavEntryModule {

    /**
     * 注册导航 Tab 的路由 Entry
     */
    @MainTab
    @Provides
    @IntoSet
    fun provideNavigatorTabEntryBuilder(): EntryProviderBuilder = {
        entry<AppRoute.MainTabRoute.NavigatorTabRoute> {
            NavigatorScreen()
        }
    }
}