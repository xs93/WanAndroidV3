package com.github.xs93.wan.main.ui

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.github.xs93.compose.theme.AppThemePreviewWrapper
import com.github.xs93.core.toast.ToastUtils
import com.github.xs93.wan.classify.compose.ClassifyScreen
import com.github.xs93.wan.home.compose.HomeScreen
import com.github.xs93.wan.main.R
import com.github.xs93.wan.mine.compose.MineScreen
import com.github.xs93.wan.navigator.compose.NavigatorScreen
import com.github.xs93.wan.router.ClassifyTabRoute
import com.github.xs93.wan.router.HomeTabRoute
import com.github.xs93.wan.router.MineTabRoute
import com.github.xs93.wan.router.NavigatorTabRoute

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:39
 * @description 首页, 底部导航栏基于 Navigation3 实现, 每个 Tab 对应一个 NavKey
 *
 */

/**
 * 底部导航 Tab 描述
 */
private data class BottomTab(
    val route: NavKey,
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int,
)

private val bottomTabs = listOf(
    BottomTab(
        HomeTabRoute,
        R.string.main_content_bottom_menu_home,
        R.drawable.main_ic_nav_menu_home
    ),
    BottomTab(
        NavigatorTabRoute,
        R.string.main_content_bottom_menu_navigator,
        R.drawable.main_ic_nav_menu_navigation
    ),
    BottomTab(
        ClassifyTabRoute,
        R.string.main_content_bottom_menu_classify,
        R.drawable.main_ic_nav_menu_tree
    ),
    BottomTab(
        MineTabRoute,
        R.string.main_content_bottom_menu_mine,
        R.drawable.main_ic_nav_menu_mine
    ),
)

@Composable
fun MainScreen(selectedTabIndex: Int? = null) {
    val context = LocalContext.current
    var lastBackClick by remember { mutableLongStateOf(0) }

    val startTab = bottomTabs[(selectedTabIndex ?: 0).coerceIn(bottomTabs.indices)]
    // Tab 返回栈: 栈顶即当前选中的 Tab, 栈中每个 Tab 唯一, 返回键逐级回退到进入时的 Tab
    val tabBackStack = remember { mutableStateListOf<NavKey>(startTab.route) }

    // 返回栈仅剩一个 Tab 时, 双击返回键退出应用; 否则交给 NavDisplay 出栈
    BackHandler(enabled = tabBackStack.size <= 1) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastBackClick > 1000) {
            lastBackClick = now
            ToastUtils.showToast("再按一次返回键退出应用")
        } else {
            (context as? Activity)?.finish()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tabBackStack.lastOrNull() == tab.route,
                        onClick = {
                            if (tabBackStack.lastOrNull() != tab.route) {
                                tabBackStack.remove(tab.route)
                                tabBackStack.add(tab.route)
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconResId),
                                contentDescription = stringResource(tab.labelResId)
                            )
                        },
                        label = { Text(text = stringResource(tab.labelResId)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = tabBackStack,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            entryProvider = entryProvider {
                entry<HomeTabRoute> { HomeScreen() }
                entry<NavigatorTabRoute> { NavigatorScreen() }
                entry<ClassifyTabRoute> { ClassifyScreen() }
                entry<MineTabRoute> { MineScreen() }
            }
        )
    }
}

@Preview
@Composable
@PreviewWrapper(wrapper = AppThemePreviewWrapper::class)
fun MainScreenPreview() {
    MainScreen(0)
}