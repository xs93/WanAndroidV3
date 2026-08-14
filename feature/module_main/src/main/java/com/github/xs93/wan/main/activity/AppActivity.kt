package com.github.xs93.wan.main.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.github.xs93.compose.theme.AppTheme
import com.github.xs93.core.ktx.launcher
import com.github.xs93.wan.main.ui.AppNavHost
import com.github.xs93.wan.main.viewmodel.AppViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:24
 * @description
 *
 */
@AndroidEntryPoint
class AppActivity : ComponentActivity() {
    private var keepOnScreenCondition by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().setKeepOnScreenCondition {
            keepOnScreenCondition
        }
        enableEdgeToEdge()
        launcher {
            delay(2000.milliseconds)
            keepOnScreenCondition = false
        }
        setContent {
            AppTheme {
                val navViewModel: AppViewModel = hiltViewModel()
                AppNavHost(
                    splashDismissed = !keepOnScreenCondition,
                    entryInstallers = navViewModel.entryInstallers,
                    appNavigator = navViewModel.appNavigator,
                    tabNavigator = navViewModel.tabNavigator
                )
            }
        }
    }
}