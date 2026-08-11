package com.github.xs93.wan.common.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.xs93.wan.common.model.PageStatus

/**
 * 页面状态容器 Compose 版, 对应原 MultiStatusLayout + PageStatus。
 *
 * @author XuShuai
 */
@Composable
fun WanStatusLayout(
    pageStatus: PageStatus,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    when (pageStatus) {
        PageStatus.Success, is PageStatus.Other -> content()

        PageStatus.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }

        PageStatus.Empty -> StatusHint(
            modifier = modifier,
            message = "暂无数据",
            showRetry = false,
            onRetry = onRetry,
        )

        PageStatus.Failed -> StatusHint(
            modifier = modifier,
            message = "加载失败，点击重试",
            showRetry = true,
            onRetry = onRetry,
        )

        PageStatus.NoNetwork -> StatusHint(
            modifier = modifier,
            message = "网络未连接，点击重试",
            showRetry = true,
            onRetry = onRetry,
        )
    }
}

@Composable
private fun StatusHint(
    message: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (showRetry) {
                Button(onClick = onRetry, modifier = Modifier.padding(top = 4.dp)) {
                    Text("重试")
                }
            }
        }
    }
}
