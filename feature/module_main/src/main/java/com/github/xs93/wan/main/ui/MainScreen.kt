package com.github.xs93.wan.main.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.github.xs93.compose.theme.AppThemePreviewWrapper
import com.github.xs93.compose.theme.mainTabNormalColor
import com.github.xs93.core.toast.ToastUtils
import com.github.xs93.wan.main.R
import com.github.xs93.wan.main.viewmodel.MainEvent
import com.github.xs93.wan.main.viewmodel.MainViewModel
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.LocalTabNavigator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:39
 * @description 首页, 底部导航栏基于 HorizontalPager 实现, 滑动/点击均可切换 Tab, 所有 Tab 页面常驻保活;
 * 各 Tab 页面内容通过 Navigation3 路由 Entry 解析, 由业务模块经 Hilt 注入, 本模块不直接依赖业务模块
 *
 */

/**
 * 底部导航 Tab 描述
 */
private data class BottomTab(
    val route: AppRoute.MainTabRoute,
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int,
)

private val bottomTabs = listOf(
    BottomTab(
        AppRoute.MainTabRoute.HomeTabRoute,
        R.string.main_content_bottom_menu_home,
        R.drawable.main_ic_nav_menu_home
    ),
    BottomTab(
        AppRoute.MainTabRoute.NavigatorTabRoute,
        R.string.main_content_bottom_menu_navigator,
        R.drawable.main_ic_nav_menu_navigation
    ),
    BottomTab(
        AppRoute.MainTabRoute.ClassifyTabRoute,
        R.string.main_content_bottom_menu_classify,
        R.drawable.main_ic_nav_menu_tree
    ),
    BottomTab(
        AppRoute.MainTabRoute.MineTabRoute,
        R.string.main_content_bottom_menu_mine,
        R.drawable.main_ic_nav_menu_mine
    )
)


private val BottomBarHeight: Dp = 64.dp
private val TabIconSize: Dp = 24.dp

/**
 * 双击返回键退出的最大间隔
 */
private const val BACK_EXIT_INTERVAL_MS = 2000L

/**
 * Main 页有状态入口，聚合 Main 专属依赖并向内容层提供最小能力。
 * 默认 [MainViewModel] 由 MainRoute 对应的 Navigation3 Entry ViewModelStore 持有。
 */
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
) {
    val tabNavigator = viewModel.tabNavigator
    val tabEntryProvider = remember(viewModel.mainTabEntryBuilders) {
        entryProvider(fallback = { key -> NavEntry(key) {} }) {
            viewModel.mainTabEntryBuilders.forEach { builder -> builder() }
        }
    }
    // initialTab 读取即消费缓冲请求，按导航器实例固定一次，避免重组重复读取。
    val initialTab = remember(tabNavigator) { tabNavigator.initialTab }
    val tabRequests = remember(tabNavigator) { tabNavigator.pendingRequests() }
    val onTabSettled = remember(tabNavigator) {
        { index: Int -> tabNavigator.reportSettled(index) }
    }

    CompositionLocalProvider(LocalTabNavigator provides tabNavigator) {
        MainScreenContent(
            tabEntryProvider = tabEntryProvider,
            initialTab = initialTab,
            tabRequests = tabRequests,
            onTabSettled = onTabSettled,
            mainEventFlow = viewModel.mainEventFlow,
        )
    }
}

/** 不依赖 Hilt 的 Main 页内容，供预览和测试直接使用。 */
@Composable
fun MainScreenContent(
    tabEntryProvider: (NavKey) -> NavEntry<NavKey> = { key -> NavEntry(key) {} },
    initialTab: Int = 0,
    tabRequests: Flow<Int> = emptyFlow(),
    onTabSettled: (Int) -> Unit = {},
    mainEventFlow: Flow<MainEvent> = emptyFlow(),
) {
    val activity = LocalActivity.current
    var lastBackClick by remember { mutableLongStateOf(0) }
    val pressBackAgainTip = stringResource(R.string.main_content_press_back_again_to_exit)

    // 有状态入口已将缓冲意图固化为初始页，避免首帧显示默认页后再跳转。
    val pagerState = rememberPagerState(
        initialPage = initialTab.coerceIn(bottomTabs.indices)
    ) {
        bottomTabs.size
    }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // 消费外部切 Tab 请求 (深链/推送/业务模块): 命令流单向驱动 Pager, 消费后意图即被清除
    LaunchedEffect(pagerState, tabRequests) {
        tabRequests.collect { tab ->
            val target = tab.coerceIn(bottomTabs.indices)
            if (target != pagerState.currentPage) {
                pagerState.scrollToPage(target)
            }
        }
    }

    // Pager 滑动/点击切换并停稳后向外汇报当前 Tab;
    // 用 settledPage 而非 currentPage, 避免拖拽中途对外抖动 Tab 状态
    LaunchedEffect(pagerState, onTabSettled) {
        snapshotFlow { pagerState.settledPage }.collect(onTabSettled)
    }

    LaunchedEffect(drawerState, mainEventFlow) {
        mainEventFlow.collectLatest { event ->
            when (event) {
                MainEvent.OpenDrawerEvent -> drawerState.open()
                MainEvent.CloseDrawerEvent -> drawerState.close()
            }
        }
    }

    // MainScreen 是 NavDisplay 的根路由, 返回键统一在此消费:
    // 非首页 Tab 先回到首页 Tab; 已在首页 Tab 时双击退出应用
    BackHandler(enabled = drawerState.isClosed) {
        if (pagerState.currentPage != 0) {
            coroutineScope.launch { pagerState.animateScrollToPage(0) }
        } else {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackClick > BACK_EXIT_INTERVAL_MS) {
                lastBackClick = now
                ToastUtils.showToast(pressBackAgainTip)
            } else {
                activity?.finish()
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .fillMaxHeight()
            ) {

            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .dropShadow(
                            shape = RectangleShape,
                            shadow = Shadow(
                                radius = 6.dp,
                                spread = 6.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            )
                        )
                        .background(MaterialTheme.colorScheme.surface)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    bottomTabs.forEachIndexed { index, tab ->
                        val selected = index == pagerState.currentPage
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = true)
                                .height(BottomBarHeight)
                                .selectable(
                                    selected = selected,
                                    role = Role.Tab,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        coroutineScope.launch {
                                            if ((pagerState.currentPage - index).absoluteValue > 1) {
                                                pagerState.scrollToPage(index)
                                            } else {
                                                pagerState.animateScrollToPage(index)
                                            }
                                        }
                                    }),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            val color =
                                if (selected) MaterialTheme.colorScheme.primary else mainTabNormalColor
                            Icon(
                                painter = painterResource(tab.iconResId),
                                contentDescription = stringResource(tab.labelResId),
                                modifier = Modifier.size(TabIconSize),
                                tint = color
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                stringResource(tab.labelResId),
                                fontSize = 14.sp,
                                color = color,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        ) { contentPadding ->
            val layoutDirection = LocalLayoutDirection.current
            val startPadding = contentPadding.calculateStartPadding(layoutDirection)
            val endPadding = contentPadding.calculateEndPadding(layoutDirection)
            val bottomPadding = contentPadding.calculateBottomPadding()

            HorizontalPager(
                pagerState,
                modifier = Modifier
                    .padding(start = startPadding, end = endPadding, bottom = bottomPadding)
                    .fillMaxSize(),
                // 所有 Tab 页面常驻, 切换时不丢失列表滚动位置等页面状态
                beyondViewportPageCount = bottomTabs.size - 1
            ) { page ->
                // 通过路由 Entry 解析 Tab 页面内容, 具体实现由各业务模块提供
                val route = bottomTabs[page].route
                val entry = remember(route, tabEntryProvider) { tabEntryProvider(route) }
                entry.Content()
            }
        }
    }
}

@Preview
@Composable
@PreviewWrapper(wrapper = AppThemePreviewWrapper::class)
fun MainScreenPreview() {
    MainScreenContent()
}