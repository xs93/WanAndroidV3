package com.github.xs93.ui.compose.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.milliseconds

/**
 * 支持无限循环与自动滑动的泛型 Banner，仅负责分页行为，不限制任何尺寸与视觉样式。
 *
 * 多项数据通过虚拟页实现无限循环；触摸时立即暂停，松手后按指定间隔重新计时。
 * [onPageChanged] 仅在页面停稳后回调，所有回调中的 position 均为 [items] 内的逻辑下标。
 * 调用方应通过 [modifier] 约束组件尺寸，并在 [content] 外部或内部实现所需视觉。
 *
 * @param items Banner 数据列表，空列表时不显示内容且不触发回调
 * @param autoScrollIntervalMillis 自动滑动时间间隔，必须大于 0
 * @param onItemClick 点击当前页面时回调逻辑位置与数据项
 * @param autoScrollEnabled 是否启用自动滑动，关闭时仍可手势滑动
 * @param onPageChanged 页面首次显示或切换停稳后回调逻辑位置与数据项
 * @param content 无作用域限制的页面内容插槽，接收逻辑位置与数据项
 */
@Composable
fun <T> AutoScrollBanner(
    modifier: Modifier = Modifier,
    items: List<T>,
    autoScrollIntervalMillis: Long,
    autoScrollEnabled: Boolean = true,
    onItemClick: (position: Int, item: T) -> Unit,
    onPageChanged: (position: Int, item: T) -> Unit = { _, _ -> },
    content: @Composable (position: Int, item: T) -> Unit,
) {
    require(autoScrollIntervalMillis > 0) { "Auto scroll interval must be greater than zero" }
    if (items.isEmpty()) return

    key(items.size) {
        AutoScrollBannerContent(
            modifier = modifier,
            items = items,
            autoScrollIntervalMillis = autoScrollIntervalMillis,
            autoScrollEnabled = autoScrollEnabled,
            onItemClick = onItemClick,
            onPageChanged = onPageChanged,
            content = content,
        )
    }
}

@Composable
private fun <T> AutoScrollBannerContent(
    modifier: Modifier,
    items: List<T>,
    autoScrollIntervalMillis: Long,
    autoScrollEnabled: Boolean,
    onItemClick: (position: Int, item: T) -> Unit,
    onPageChanged: (position: Int, item: T) -> Unit,
    content: @Composable (position: Int, item: T) -> Unit,
) {
    val itemCount = items.size
    val virtualPageCount = if (itemCount > 1) Int.MAX_VALUE else 1
    val initialPage = remember(itemCount) {
        if (itemCount == 1) {
            0
        } else {
            val middlePage = Int.MAX_VALUE / 2
            middlePage - middlePage % itemCount
        }
    }
    val pagerState = rememberPagerState(initialPage = initialPage) { virtualPageCount }
    val currentItems by rememberUpdatedState(items)
    val currentOnItemClick by rememberUpdatedState(onItemClick)
    val currentOnPageChanged by rememberUpdatedState(onPageChanged)
    var isTouched by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState, autoScrollEnabled, autoScrollIntervalMillis) {
        if (itemCount <= 1 || !autoScrollEnabled) return@LaunchedEffect

        snapshotFlow { isTouched }.collectLatest { touched ->
            if (touched) return@collectLatest
            while (true) {
                delay(autoScrollIntervalMillis.milliseconds)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .map { virtualPage -> virtualPage % itemCount }
            .distinctUntilChanged()
            .collect { position ->
                currentOnPageChanged(position, currentItems[position])
            }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    try {
                        awaitFirstDown(requireUnconsumed = false)
                        isTouched = true
                        waitForUpOrCancellation()
                    } finally {
                        isTouched = false
                    }
                }
            }
            .clickable(
                interactionSource = null,
                indication = null,
            ) {
                val position = pagerState.currentPage % itemCount
                currentOnItemClick(position, currentItems[position])
            },
    ) { virtualPage ->
        val position = virtualPage % itemCount
        content(position, items[position])
    }
}
