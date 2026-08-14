package com.github.xs93.wan.main.di

import com.github.xs93.wan.main.navigation.TabNavigatorImpl
import com.github.xs93.wan.router.AppNavigator
import com.github.xs93.wan.router.TabNavigator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description 导航相关依赖注入
 *
 * 必须是应用级单例: 返回栈 attach 在宿主组合上, 深链/推送等应用级入口与业务模块
 * ViewModel 注入的必须是同一实例; 若用 ViewModelScoped, 每个 ViewModel 各拿一份
 * 空栈新实例, 导航会静默失效
 */
@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {

    /**
     * 绑定应用级导航器
     */
    @Singleton
    @Provides
    fun provideAppNavigator(): AppNavigator {
        return AppNavigator()
    }
}

/**
 * Tab 导航绑定。缓冲通道必须是应用级单例: 深链/推送意图可能先于宿主组合到达,
 * 若随 ViewModel 销毁则意图丢失
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class TabNavigatorModule {

    @Singleton
    @Binds
    abstract fun bindTabNavigator(impl: TabNavigatorImpl): TabNavigator
}
