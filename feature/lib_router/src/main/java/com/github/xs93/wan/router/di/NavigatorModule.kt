package com.github.xs93.wan.router.di

import com.github.xs93.wan.router.nav.AppNavigator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/17 19:38
 * @description
 * 
 */
@Module
@InstallIn(SingletonComponent::class)
object NavigatorModule {

    /**
     * 绑定应用级导航器
     */
    @Singleton
    @Provides
    fun provideAppNavigator(): AppNavigator {
        return AppNavigator()
    }
}