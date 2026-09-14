package com.github.xs93.mvi

import androidx.lifecycle.ViewModel

/**
 *
 * 基础ViewModel对象
 *
 * @author xushuai
 * @date   2022/5/5-21:21
 * @email  466911254@qq.com
 */
abstract class BaseViewModel : ViewModel() {

    private val _commonEventFlow by mviEvents<CommonUiEvent>()
    val commonEventFlow by lazy { _commonEventFlow.flow }

    protected fun showLoadingDialog() {
        _commonEventFlow.send(CommonUiEvent.ShowLoadingDialog)
    }

    protected fun hideLoadingDialog() {
        _commonEventFlow.send(CommonUiEvent.HideLoadingDialog)
    }
}