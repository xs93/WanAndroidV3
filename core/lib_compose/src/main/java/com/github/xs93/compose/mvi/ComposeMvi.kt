package com.github.xs93.compose.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.github.xs93.compose.widget.WanLoadingDialog
import com.github.xs93.ui.base.viewmodel.BaseViewModel
import com.github.xs93.ui.base.viewmodel.CommonUiEvent
import kotlinx.coroutines.flow.Flow

/**
 * MVI 在 Compose 侧的桥接工具。
 *
 * MVI 内核(mviStates/mviActions/mviEvents)是纯 Kotlin + Flow, 与 View 无耦合, 可直接复用:
 * - State: 直接用官方 collectAsStateWithLifecycle()
 * - Event: 用 [EventEffect] 一次性消费(对标原 View 侧 observerEvent)
 * - loading(CommonUiEvent): 用 [CommonEventHandler] 状态驱动展示 [WanLoadingDialog]
 *
 * @author XuShuai
 */

/**
 * 收集一次性事件流。仅在生命周期 >= STARTED 时收集, 对标原 observerEvent 语义。
 */
@Composable
fun <T> EventEffect(flow: Flow<T>, onEvent: (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    androidx.compose.runtime.LaunchedEffect(flow, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { currentOnEvent(it) }
        }
    }
}

/**
 * 处理 BaseViewModel 的公共事件(loading 弹窗)。放在屏幕内任意位置即可。
 */
@Composable
fun CommonEventHandler(viewModel: BaseViewModel) {
    var showLoading by remember { mutableStateOf(false) }
    EventEffect(viewModel.commonEventFlow) { event ->
        showLoading = when (event) {
            is CommonUiEvent.ShowLoadingDialog -> true
            is CommonUiEvent.HideLoadingDialog -> false
        }
    }
    if (showLoading) {
        WanLoadingDialog()
    }
}

/**
 * 屏幕脚手架约定: 内置公共事件(loading)处理。每个 Compose 屏用它包裹内容即可获得 loading 能力。
 */
@Composable
fun WanScreenScaffold(
    viewModel: BaseViewModel,
    content: @Composable () -> Unit,
) {
    content()
    CommonEventHandler(viewModel)
}