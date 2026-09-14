package com.github.xs93.wan.mine.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.router.AppRoute
import com.github.xs93.wan.router.LocalTabNavigator
import com.github.xs93.wan.router.nav.LocalAppNavigator

/**
 * 我的页 Compose 版(骨架, 业务待实现)。当前保留音乐播放测试的播放/暂停按钮。
 *
 * @author XuShuai
 */
@Composable
fun MineScreen(
    onPlay: () -> Unit = {},
    onPause: () -> Unit = {},
) {

    val tabNavigator = LocalTabNavigator.current
    val appNavigator = LocalAppNavigator.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "我的",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = {
                    // 先写意图再导航: MainRoute 是单例路由, 已在栈中则复用不新建
                    tabNavigator.requestTab(2)
                    appNavigator.appNavigateTo(AppRoute.MainRoute)
                }) { Text("播放") }
                OutlinedButton(onClick = onPause) { Text("暂停") }
            }
        }
    }
}

@Preview
@Composable
private fun MineScreenPreview() {
    AppTheme {
        MineScreen()
    }
}