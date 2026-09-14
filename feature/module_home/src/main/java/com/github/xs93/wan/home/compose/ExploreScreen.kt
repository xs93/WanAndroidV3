package com.github.xs93.wan.home.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.github.xs93.ui.compose.widget.AutoScrollBanner
import com.github.xs93.wan.home.viewmodel.ExploreUiAction
import com.github.xs93.wan.home.viewmodel.ExploreViewModel
import com.github.xs93.wan.model.entity.Banner
import com.github.xs93.wan.model.event.CollectEvent

private const val BANNER_AUTO_SCROLL_INTERVAL_MILLIS = 3000L

/**
 * 探索页 Compose 版(Banner 头部 + 文章列表 + 刷新/加载/收藏/状态)。
 *
 * @author XuShuai
 */
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel = hiltViewModel(),
    isCurrentPage: Boolean = true,
) {
    val context = LocalContext.current
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()

    ArticleListPage(
        viewModel = viewModel,
        pageStatus = state.pageStatus,
        listState = state.articlesListState,
        isCurrentPage = isCurrentPage,
        onInit = { viewModel.uiAction.send(ExploreUiAction.InitPageData) },
        onRefresh = { viewModel.uiAction.send(ExploreUiAction.RequestArticleData(true)) },
        onLoadMore = { viewModel.uiAction.send(ExploreUiAction.RequestArticleData(false)) },
        onArticleClick = { openArticle(context, it.link) },
        onCollectClick = {
            viewModel.uiAction.send(ExploreUiAction.CollectArticle(CollectEvent(it.id, !it.collect)))
        },
        header = {
            val banners = state.banners
            if (banners.isNotEmpty()) {
                item(key = "__banner__") {
                    ExploreBanner(
                        banners = banners,
                        autoScrollEnabled = isCurrentPage,
                        onItemClick = { _, banner -> openArticle(context, banner.url) },
                    )
                }
            }
        },
    )
}

@Composable
private fun ExploreBanner(
    banners: List<Banner>,
    autoScrollEnabled: Boolean,
    onItemClick: (position: Int, item: Banner) -> Unit,
) {
    var currentPosition by remember(banners.size) { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 8.dp)
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        AutoScrollBanner(
            modifier = Modifier.fillMaxSize(),
            items = banners,
            autoScrollIntervalMillis = BANNER_AUTO_SCROLL_INTERVAL_MILLIS,
            autoScrollEnabled = autoScrollEnabled,
            onItemClick = onItemClick,
            onPageChanged = { position, _ -> currentPosition = position },
        ) { _, banner ->
            AsyncImage(
                model = banner.imagePath,
                contentDescription = banner.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(banners.size) { index ->
                val selected = currentPosition == index
                Box(
                    modifier = Modifier
                        .size(width = if (selected) 16.dp else 6.dp, height = 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color(0xFF666666)
                            },
                        ),
                )
            }
        }
    }
}
