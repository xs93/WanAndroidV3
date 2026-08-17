package com.github.xs93.wan.router.di

import javax.inject.Qualifier

/**
 * 主页 Tab 路由 Entry 的 Dagger 限定符: 各业务模块用 `@MainTab @Provides @IntoSet` 贡献 Tab builder,
 * 宿主以 [MainTab] 单独聚合为一个 Set, 与普通 Screen 路由 Entry 的 Set 靠类型区分,
 * 取代 `@Named("mainTab")` 字符串魔法值
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class MainTab