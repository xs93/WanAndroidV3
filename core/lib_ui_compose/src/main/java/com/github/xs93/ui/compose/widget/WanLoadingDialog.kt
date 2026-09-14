package com.github.xs93.ui.compose.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * 通用加载弹窗, 对应原 View 体系里由 ILoadingDialogControl 展示的 loading。
 * Compose 侧改为状态驱动: 由 [CommonEventHandler] 根据 CommonUiEvent 控制显隐。
 *
 * @author XuShuai
 */
@Composable
fun WanLoadingDialog(
    cancelable: Boolean = false,
    onDismissRequest: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = cancelable,
            dismissOnClickOutside = cancelable,
        ),
    ) {
        Surface(
            shape = androidx.compose.material3.MaterialTheme.shapes.medium,
            tonalElevation = 6.dp,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
