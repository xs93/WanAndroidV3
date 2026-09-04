package com.github.xs93.wan.home.di

import com.github.xs93.wan.common.service.IMainService
import com.github.xs93.wan.home.compose.HomeScreen
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.di.EntryProviderBuilder
import com.github.xs93.wan.router.di.MainTab
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description Home 模块路由 Entry 贡献
 */
@Module
@InstallIn(ActivityRetainedComponent::class)
object HomeNavEntryModule {

    /**
     * 注册首页 Tab 的路由 Entry
     */
    @MainTab
    @Provides
    @IntoSet
    fun provideHomeTabEntryBuilder(mainService: IMainService): EntryProviderBuilder = {
        entry<AppRoute.MainTabRoute.HomeTabRoute> {
            HomeScreen(onMenuClick = mainService::openDrawer)
        }
    }
}