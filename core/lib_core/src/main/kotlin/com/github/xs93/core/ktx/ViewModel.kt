package com.github.xs93.core.ktx

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.github.xs93.core.AppInject

/**
 * ViewModel 字符串资源扩展
 *
 * @author XuShuai
 */
fun ViewModel.getString(@StringRes resId: Int, vararg formatArgs: Any?): String {
    return AppInject.getApp().getString(resId, *formatArgs)
}
