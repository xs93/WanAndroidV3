package com.github.xs93.ui.view.base.mvi

import androidx.activity.ComponentActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * MVI 状态与事件的 View 侧观察扩展(对标 Compose 侧的 EventEffect / collectAsStateWithLifecycle)。
 *
 * @author XuShuai
 */
fun <R> ComponentActivity.observerState(
    flow: Flow<R>,
    areEquivalent: ((old: R, new: R) -> Boolean)? = null,
    action: suspend (R) -> Unit
) {
    val tempFlow = flow.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
    if (areEquivalent != null) {
        tempFlow.distinctUntilChanged(areEquivalent)
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { action.invoke(it) }
            .launchIn(lifecycleScope)
    } else {
        tempFlow.distinctUntilChanged()
            .onEach {
                action.invoke(it)
            }
            .launchIn(lifecycleScope)
    }
}

fun <R> Fragment.observerState(
    flow: Flow<R>,
    areEquivalent: ((old: R, new: R) -> Boolean)? = null,
    action: suspend (R) -> Unit
) {
    val tempFlow = flow.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
    if (areEquivalent != null) {
        tempFlow
            .distinctUntilChanged(areEquivalent)
            .onEach { action.invoke(it) }
            .launchIn(viewLifecycleOwner.lifecycleScope)
    } else {
        tempFlow.distinctUntilChanged()
            .onEach { action.invoke(it) }
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }
}

fun <R> ComponentActivity.observerEvent(flow: Flow<R>, action: suspend (R) -> Unit) {
    flow.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
        .onEach {
            action.invoke(it)
        }
        .launchIn(lifecycleScope)
}

fun <R> Fragment.observerEvent(flow: Flow<R>, action: suspend (R) -> Unit) {
    flow.flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
        .onEach {
            action.invoke(it)
        }
        .launchIn(viewLifecycleOwner.lifecycleScope)
}
