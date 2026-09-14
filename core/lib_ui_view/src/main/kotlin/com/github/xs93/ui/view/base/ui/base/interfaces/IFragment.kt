package com.github.xs93.ui.view.base.ui.base.interfaces

import android.os.Bundle
import android.view.View
import androidx.annotation.LayoutRes

/**
 * Fragment基类封装方法
 *
 * @author XuShuai
 * @version v1.0
 * @date 2024/2/27 15:49
 * @email 466911254@qq.com
 */
interface IFragment {

    @get:LayoutRes
    val contentLayoutId: Int

    fun initParams(arguments: Bundle?) {}

    /** 初始化View */
    fun initView(view: View, savedInstanceState: Bundle?)

    /** 初始化订阅观察者 */
    fun initObserver(savedInstanceState: Bundle?) {}

    /** 初始化数据 */
    fun initData(savedInstanceState: Bundle?) {}
}