package com.github.xs93.wan.home.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.xs93.wan.common.compose.WanBanner
import com.github.xs93.wan.home.viewmodel.ExploreUiAction
import com.github.xs93.wan.home.viewmodel.ExploreViewModel
import com.github.xs93.wan.model.event.CollectEvent

/**
 * 探索页 Compose 版(Banner 头部 + 文章列表 + 刷新/加载/收藏/状态)。
 *
 * @author XuShuai
 */
@Composable
fun ExploreScreen(viewModel: ExploreViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()

    ArticleListPage(
        viewModel = viewModel,
        pageStatus = state.pageStatus,
        listState = state.articlesListState,
        onInit = { viewModel.uiAction.send(ExploreUiAction.InitPageData) },
        onRefresh = { viewModel.uiAction.send(ExploreUiAction.RequestArticleData(true)) },
        onLoadMore = { viewModel.uiAction.send(ExploreUiAction.RequestArticleData(false)) },
        onArticleClick = { openArticle(context, it.link) },
        onCollectClick = {
            viewModel.uiAction.send(
                ExploreUiAction.CollectArticle(
                    CollectEvent(
                        it.id,
                        !it.collect
                    )
                )
            )
        },
        header = {
            val banners = state.banners
            if (banners.isNotEmpty()) {
                item(key = "__banner__") {
                    WanBanner(banners = banners, onClick = { openArticle(context, it.url) })
                }
            }
        },
    )
}