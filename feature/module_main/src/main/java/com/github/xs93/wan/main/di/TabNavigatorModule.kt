package com.github.xs93.wan.main.di

import com.github.xs93.wan.main.navigation.TabNavigatorImpl
import com.github.xs93.wan.router.TabNavigator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/12
 * @description 导航相关依赖注入
 *
 */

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