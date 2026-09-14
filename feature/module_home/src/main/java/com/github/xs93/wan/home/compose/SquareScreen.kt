package com.github.xs93.wan.home.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.xs93.wan.home.viewmodel.SquareUiAction
import com.github.xs93.wan.home.viewmodel.SquareViewModel
import com.github.xs93.wan.model.event.CollectEvent

/**
 * 广场页 Compose 版(文章列表 + 刷新/加载/收藏/状态)。
 *
 * @author XuShuai
 */
@Composable
fun SquareScreen(
    viewModel: SquareViewModel = hiltViewModel(),
    isCurrentPage: Boolean = true,
) {
    val context = LocalContext.current
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()

    ArticleListPage(
        viewModel = viewModel,
        pageStatus = state.pageStatus,
        listState = state.articlesListState,
        isCurrentPage = isCurrentPage,
        onInit = { viewModel.uiAction.send(SquareUiAction.InitPageData) },
        onRefresh = { viewModel.uiAction.send(SquareUiAction.RequestArticleData(true)) },
        onLoadMore = { viewModel.uiAction.send(SquareUiAction.RequestArticleData(false)) },
        onArticleClick = { openArticle(context, it.link) },
        onCollectClick = {
            viewModel.uiAction.send(SquareUiAction.CollectArticle(CollectEvent(it.id, !it.collect)))
        },
    )
}
