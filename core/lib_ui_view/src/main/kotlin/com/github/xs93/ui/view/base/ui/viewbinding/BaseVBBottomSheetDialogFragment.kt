package com.github.xs93.ui.view.base.ui.viewbinding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.github.xs93.ui.view.base.ui.base.BaseBottomSheetDialogFragment

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/4/30
 * @description BottomSheetDialogFragment 基类
 *
 */
abstract class BaseVBBottomSheetDialogFragment<VB : ViewBinding>(
    private val inflate: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : BaseBottomSheetDialogFragment() {

    private var _vBinding: VB? = null
    protected val vBinding: VB get() = _vBinding!!

    final override val contentLayoutId: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _vBinding = inflate.invoke(inflater, container, false)
        return _vBinding?.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _vBinding = null
    }

    fun withVBinding(block: VB.() -> Unit) {
        _vBinding?.block()
    }
}