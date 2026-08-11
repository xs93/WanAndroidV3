package com.github.xs93.wan.main.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.github.xs93.compose.theme.AppTheme
import com.github.xs93.wan.router.MainRoute
import com.github.xs93.wan.router.StartRoute

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:26
 * @description
 * 
 */

@Composable
fun AppNavHost(splashDismissed: Boolean = true) {
    val backStack = remember { mutableStateListOf<NavKey>(StartRoute) }
    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<StartRoute> {
                StartScreen(splashDismissed = splashDismissed) { selectedTabIndex ->
                    backStack.clear()
                    backStack.add(MainRoute(selectedTabIndex))
                }
            }
            entry<MainRoute> {
                MainScreen(it.selectedTabIndex)
            }
        })
}

@Preview
@Composable
fun AppNavHostPreview() {
    AppTheme {
        val dispatcherOwner = rememberNavigationEventDispatcherOwner(parent = null)
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides dispatcherOwner) {
            AppNavHost()
        }
    }
}