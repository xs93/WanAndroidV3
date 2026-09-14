package com.github.xs93.wan.home.compose

import android.content.Context
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.github.xs93.compose.mvi.WanScreenScaffold
import com.github.xs93.ui.base.viewmodel.BaseViewModel
import com.github.xs93.wan.common.compose.ArticleList
import com.github.xs93.wan.common.compose.WanStatusLayout
import com.github.xs93.wan.common.model.ListState
import com.github.xs93.wan.common.model.PageStatus
import com.github.xs93.wan.model.entity.Article
import com.github.xs93.wan.router.PageRouterPath
import com.therouter.TheRouter
import kotlinx.coroutines.flow.first

/**
 * 文章列表页通用骨架, 供 Explore/Square/Answer 复用。
 *
 * [isCurrentPage] 为 false 时只完成预组合，不触发初始化请求；首次变为 true 后执行一次 [onInit]。
 *
 * @author XuShuai
 */
@Composable
internal fun ArticleListPage(
    modifier: Modifier = Modifier,
    viewModel: BaseViewModel,
    pageStatus: PageStatus,
    listState: ListState<Article>,
    isCurrentPage: Boolean = true,
    onInit: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onArticleClick: (Article) -> Unit,
    onCollectClick: (Article) -> Unit,
    header: (LazyListScope.() -> Unit)? = null,
) {
    val currentIsCurrentPage by rememberUpdatedState(isCurrentPage)
    val currentOnInit by rememberUpdatedState(onInit)
    LaunchedEffect(Unit) {
        snapshotFlow { currentIsCurrentPage }.first { it }
        currentOnInit()
    }
    WanScreenScaffold(viewModel) {
        WanStatusLayout(
            pageStatus = pageStatus,
            modifier = modifier,
            onRetry = onInit,
        ) {
            ArticleList(
                listState = listState,
                onRefresh = onRefresh,
                onLoadMore = onLoadMore,
                onArticleClick = onArticleClick,
                onCollectClick = onCollectClick,
                header = header,
            )
        }
    }
}

/** 打开文章 WebView 页(复用原 TheRouter 路由与参数 key)。 */
internal fun openArticle(context: Context, url: String?) {
    if (url.isNullOrEmpty()) return
    TheRouter.build(PageRouterPath.ACTIVITY_ARTICLE_WEB)
        .withString("params_url", url)
        .navigation(context)
}