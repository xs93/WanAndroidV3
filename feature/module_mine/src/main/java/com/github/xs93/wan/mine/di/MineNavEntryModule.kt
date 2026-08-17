package com.github.xs93.wan.mine.di

import com.github.xs93.wan.mine.compose.MineScreen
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
 * @description Mine 模块路由 Entry 贡献
 */
@Module
@InstallIn(SingletonComponent::class)
object MineNavEntryModule {

    /**
     * 注册我的 Tab 的路由 Entry
     */
    @MainTab
    @Provides
    @IntoSet
    fun provideMineTabEntryBuilder(): EntryProviderBuilder = {
        entry<AppRoute.MainTabRoute.MineTabRoute> {
            MineScreen()
        }
    }
}