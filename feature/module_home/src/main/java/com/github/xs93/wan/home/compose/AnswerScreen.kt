package com.github.xs93.wan.home.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.xs93.wan.home.viewmodel.AnswerUiAction
import com.github.xs93.wan.home.viewmodel.AnswerViewModel
import com.github.xs93.wan.model.event.CollectEvent

/**
 * 问答页 Compose 版(文章列表 + 刷新/加载/收藏/状态)。
 *
 * @author XuShuai
 */
@Composable
fun AnswerScreen(
    viewModel: AnswerViewModel = hiltViewModel(),
    isCurrentPage: Boolean = true,
) {
    val context = LocalContext.current
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()

    ArticleListPage(
        viewModel = viewModel,
        pageStatus = state.pageStatus,
        listState = state.articlesListState,
        isCurrentPage = isCurrentPage,
        onInit = { viewModel.uiAction.send(AnswerUiAction.InitPageData) },
        onRefresh = { viewModel.uiAction.send(AnswerUiAction.RequestArticleData(true)) },
        onLoadMore = { viewModel.uiAction.send(AnswerUiAction.RequestArticleData(false)) },
        onArticleClick = { openArticle(context, it.link) },
        onCollectClick = {
            viewModel.uiAction.send(AnswerUiAction.CollectArticle(CollectEvent(it.id, !it.collect)))
        },
    )
}
