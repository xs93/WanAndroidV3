package com.github.xs93.wan.common.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.xs93.wan.common.model.ListState
import com.github.xs93.wan.common.model.ListUiState
import com.github.xs93.wan.model.entity.Article

/**
 * 通用文章列表 Compose 版, 对应原 SwipeRefresh + RecyclerView + BRVAH(CommonArticleListAdapter +
 * TrailingLoadStateAdapter)。
 *
 * - 下拉刷新: [PullToRefreshBox]
 * - 上拉加载: 滚动接近底部自动触发(对齐原 preloadSize=4)
 * - [header] 用于 Explore 页在列表顶部插入 Banner
 *
 * @author XuShuai
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleList(
    listState: ListState<Article>,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onArticleClick: (Article) -> Unit,
    onCollectClick: (Article) -> Unit,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    header: (LazyListScope.() -> Unit)? = null,
) {
    val uiState = listState.listUiState
    val isRefreshing = uiState is ListUiState.RequestStart && uiState.refreshing

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
        ) {
            header?.invoke(this)
            items(items = listState.data, key = { it.id }) { article ->
                ArticleItem(
                    article = article,
                    onClick = onArticleClick,
                    onCollectClick = onCollectClick,
                )
            }
            if (listState.data.isNotEmpty()) {
                item(key = "__list_footer__") {
                    ListFooter(uiState = uiState, onRetry = onLoadMore)
                }
            }
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val total = layoutInfo.totalItemsCount
            if (total == 0) {
                false
            } else {
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisible >= total - 1 - 4
            }
        }
    }
    LaunchedEffect(shouldLoadMore, listState.listUiState, listState.data.size) {
        if (shouldLoadMore && listState.canLoadMore()) {
            onLoadMore()
        }
    }
}

private fun ListState<Article>.canLoadMore(): Boolean {
    if (data.isEmpty()) return false
    return when (val s = listUiState) {
        is ListUiState.RequestFinish -> !s.noMoreData
        is ListUiState.RequestStart -> false
        is ListUiState.RequestFinishFailed -> false
        ListUiState.IDLE -> false
    }
}

@Composable
private fun ListFooter(uiState: ListUiState, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (uiState) {
            is ListUiState.RequestStart -> if (!uiState.refreshing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = "加载中...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            is ListUiState.RequestFinish -> if (uiState.noMoreData) {
                Text(
                    text = "没有更多了",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            is ListUiState.RequestFinishFailed -> if (!uiState.refreshing) {
                Text(
                    text = "加载失败，点击重试",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable { onRetry() },
                )
            }

            ListUiState.IDLE -> Unit
        }
    }
}
