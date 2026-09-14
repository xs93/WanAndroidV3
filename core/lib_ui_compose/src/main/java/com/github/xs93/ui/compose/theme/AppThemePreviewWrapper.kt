package com.github.xs93.ui.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/8/11 16:45
 * @description AppTheme预览
 * 
 */
class AppThemePreviewWrapper : PreviewWrapperProvider {
    @Composable
    override fun Wrap(content: @Composable (() -> Unit)) {
        AppTheme(content = content)
    }
}