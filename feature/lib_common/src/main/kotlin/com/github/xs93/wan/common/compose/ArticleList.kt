package com.github.xs93.wan.common.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.common.R
import com.github.xs93.wan.common.model.ListState
import com.github.xs93.wan.common.model.ListUiState
import com.github.xs93.wan.model.entity.Article
import com.github.xs93.wan.model.entity.Tag
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()

    // 滚动超过 1000px(约滚过首屏)后显示回到顶部按钮
    val showBackToTop by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex > 3 || lazyListState.firstVisibleItemScrollOffset > 1000 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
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

        AnimatedVisibility(
            visible = showBackToTop,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 48.dp),
        ) {
            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        // 距离较远时先瞬间跳到第 10 项, 剩余短距离用动画滚完, 避免长距离动画过慢
                        if (lazyListState.firstVisibleItemIndex > 5) {
                            lazyListState.scrollToItem(5)
                        }
                        lazyListState.animateScrollToItem(0)
                    }
                },
            ) {
                Icon(
                    painter = painterResource(com.github.xs93.wan.res.R.drawable.common_scroll_to_top),
                    contentDescription = stringResource(R.string.common_back_to_top),
                )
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

@Preview
@Composable
private fun ArticleListPreview() {
    AppTheme {
        ArticleList(
            listState = ListState(
                listUiState = ListUiState.RequestFinish(refreshing = false, noMoreData = true),
                data = previewArticles,
                curPage = 0,
            ),
            onRefresh = {},
            onLoadMore = {},
            onArticleClick = {},
            onCollectClick = {},
        )
    }
}

private val previewArticles = listOf(
    previewArticle(
        id = 1,
        author = "xs93",
        title = "Jetpack Compose 自定义列表项完全指南",
        collect = true,
        fresh = true,
        isTop = true,
    ),
    previewArticle(
        id = 2,
        author = "鸿洋",
        title = "Flutter 与 Compose 混合开发实践",
        collect = false,
        fresh = false,
        isTop = false,
    ),
    previewArticle(
        id = 3,
        author = "郭霖",
        title = "Kotlin 协程深度解析",
        collect = true,
        fresh = false,
        isTop = false,
    ),
)

private fun previewArticle(
    id: Int,
    author: String,
    title: String,
    collect: Boolean,
    fresh: Boolean,
    isTop: Boolean,
) = Article(
    adminAdd = false,
    apkLink = "",
    audit = 1,
    author = author,
    canEdit = false,
    chapterId = 408,
    chapterName = "自定义 View",
    collect = collect,
    courseId = 13,
    desc = "",
    descMd = "",
    envelopePic = "",
    fresh = fresh,
    host = "",
    id = id,
    isAdminAdd = false,
    link = "https://www.wanandroid.com/blog/show/$id",
    niceDate = "2026-09-14 10:30",
    niceShareDate = "",
    origin = "",
    prefix = "",
    projectLink = "",
    publishTime = 0L,
    realSuperChapterId = 408,
    selfVisible = 0,
    shareDate = null,
    shareUser = "",
    superChapterId = 408,
    superChapterName = "体系",
    tags = listOf(Tag("Compose", "")),
    title = title,
    type = if (isTop) 1 else 0,
    userId = 1,
    visible = 1,
    zan = 0,
)