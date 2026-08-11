package com.github.xs93.wan.main.ui

import android.app.Activity
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:39
 * @description 首页
 * 
 */

@Composable
fun MainScreen() {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true
    }
    Text("首页")
}

@Preview
@Composable
fun MainScreenPreview() {

}