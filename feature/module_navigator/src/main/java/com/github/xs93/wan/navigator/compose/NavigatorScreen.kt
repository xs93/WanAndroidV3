package com.github.xs93.wan.navigator.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.navigator.R

/**
 * 导航页 Compose 版(顶部 Tab: 导航/体系/教程, 对应旧 NavigatorFragment)。
 *
 * @author XuShuai
 */
@Composable
fun NavigatorScreen() {
    val tabs = navigatorTabs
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
//                R.string.navigator_tab_series -> SeriesScreen()
//                R.string.navigator_tab_tutorial -> TutorialScreen()
//                else -> PlaceholderScreen(title = stringResource(R.string.navigator_tab_navigator))
//            }
//        }
    }
}

private val navigatorTabs = listOf(
    R.string.navigator_tab_navigator,
    R.string.navigator_tab_series,
    R.string.navigator_tab_tutorial,
)

@Preview
@Composable
private fun NavigatorScreenPreview() {
    AppTheme {
        NavigatorScreen()
    }
}