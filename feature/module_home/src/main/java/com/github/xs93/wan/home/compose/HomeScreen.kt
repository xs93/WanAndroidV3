package com.github.xs93.wan.home.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.xs93.compose.theme.AppTheme
import com.github.xs93.wan.home.R

/**
 * 首页 Compose 版(顶部 Tab: 探索/广场/问答, 对应旧 HomeFragment)。
 *
 * @author XuShuai
 */
@Composable
fun HomeScreen() {
    val tabs = homeTabs
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
//        TabRow(selectedTabIndex = pagerState.currentPage) {
//            tabs.forEachIndexed { index, titleResId ->
//                Tab(
//                    selected = pagerState.currentPage == index,
//                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
//                    text = { Text(text = stringResource(titleResId)) }
//                )
//            }
//        }
//        HorizontalPager(
//            state = pagerState,
//            modifier = Modifier.fillMaxSize()
//        ) { page ->
//            when (tabs[page]) {
//                R.string.home_tab_square -> SquareScreen()
//                R.string.home_tab_answer -> AnswerScreen()
//                else -> ExploreScreen()
//            }
//        }
    }
}

private val homeTabs = listOf(
    R.string.home_tab_explore,
    R.string.home_tab_square,
    R.string.home_tab_answer,
)

@Preview
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        HomeScreen()
    }
}