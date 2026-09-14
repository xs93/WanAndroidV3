package com.github.xs93.wan.home.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.ui.compose.widget.WrapContentTabRow
import com.github.xs93.ui.compose.widget.WrapContentTabRowDefaults
import com.github.xs93.wan.home.R

/**
 * 首页 Compose 版(顶部 Tab: 探索/广场/问答, 对应旧 HomeFragment)。
 *
 * @author XuShuai
 */

private val homeTabs = listOf(
    R.string.home_tab_explore,
    R.string.home_tab_square,
    R.string.home_tab_answer,
)

@Composable
fun HomeScreen(onMenuClick: () -> Unit = {}) {
    val tabs = homeTabs
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(42.dp)
        ) {
            WrapContentTabRow(
                pagerState = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { index, selected, onClick ->
                WrapContentTabRowDefaults.Tab(
                    selected = selected,
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        stringResource(tabs[index]),
                        fontSize = 14.sp,
                        color = it,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                }
            }
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
                    .size(40.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.home_ic_menu_24dp),
                    contentDescription = stringResource(R.string.home_open_drawer),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = tabs.size - 1
        ) { page ->
            val isCurrentPage = page == pagerState.settledPage
            when (page) {
                0 -> ExploreScreen(isCurrentPage = isCurrentPage)
                1 -> SquareScreen(isCurrentPage = isCurrentPage)
                2 -> AnswerScreen(isCurrentPage = isCurrentPage)
                else -> error("Unknown home tab index: $page")
            }
        }
    }
}


@Preview
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        HomeScreen()
    }
}