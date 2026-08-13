package com.github.xs93.wan.main.di

import com.github.xs93.wan.router.AppNavigator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description 导航相关依赖注入, 向业务模块暴露 AppNavigator ,生命周期在ViewModel中单例
 */
@Module
@InstallIn(ViewModelComponent::class)
object NavigationModule {
    /**
     * 绑定应用级导航器
     */
    @ViewModelScoped
    @Provides
    fun provideAppNavigator(): AppNavigator {
        return AppNavigator()
    }
}