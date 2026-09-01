package com.github.xs93.wan.main.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.github.xs93.compose.theme.AppThemePreviewWrapper
import com.github.xs93.core.ktx.findActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 14:30
 * @description 启动页
 * 
 */

@Composable
fun StartScreen(splashDismissed: Boolean, toMain: (selectedTabIndex: Int) -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = context.findActivity().window
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        onDispose {
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        }
    }
    var countdownTime by remember { mutableIntStateOf(5) }
    // 数字缩放动画：每次倒计时数字变化时，从大缩放到正常大小，同时从透明渐变到不透明。
    // 与倒计时一样等待系统 SplashScreen 退出: 否则首个数字的动画会在 Splash 遮挡期间播完,
    // Splash 退出时 5 的 alpha 已淡出为 0, 表现为 5 不显示
    val numberScale = remember { Animatable(3f) }
    val numberAlpha = remember { Animatable(1f) }
    LaunchedEffect(countdownTime, splashDismissed) {
        if (!splashDismissed) return@LaunchedEffect
        numberScale.snapTo(3f)
        numberAlpha.snapTo(1f)
        launch { numberScale.animateTo(1f, tween(1000)) }
        launch { numberAlpha.animateTo(0f, tween(1000, delayMillis = 500)) }
    }
    // 等待系统 SplashScreen 退出后再开始倒计时，避免倒计时在 Splash 显示期间提前进行
    LaunchedEffect(splashDismissed) {
        if (!splashDismissed) return@LaunchedEffect
        while (countdownTime >= 1) {
            delay(1000.milliseconds)
            countdownTime--
        }
        delay(1000.milliseconds)
        toMain.invoke(1)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = countdownTime.toString(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 40.sp,
            modifier = Modifier
                .wrapContentSize(Alignment.Center)
                .scale(numberScale.value)
                .alpha(numberAlpha.value)
        )
    }
}

@Preview
@Composable
@PreviewWrapper(wrapper = AppThemePreviewWrapper::class)
fun StartScreenPreview() {
    StartScreen(splashDismissed = true) {}
}