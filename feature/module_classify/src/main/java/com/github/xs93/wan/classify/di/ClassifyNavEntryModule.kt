package com.github.xs93.wan.classify.di

import com.github.xs93.wan.classify.compose.ClassifyScreen
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.EntryProviderInstaller
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description Classify 模块路由 Entry 贡献
 */
@Module
@InstallIn(SingletonComponent::class)
object ClassifyNavEntryModule {

    /**
     * 注册分类 Tab 的路由 Entry
     */
    @Provides
    @IntoSet
    fun provideClassifyTabEntry(): EntryProviderInstaller = {
        entry<AppRoute.MainTabRoute.ClassifyTabRoute> {
            ClassifyScreen()
        }
    }
}