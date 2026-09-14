package com.github.xs93.ui.compose.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.github.xs93.ui.compose.theme.AppTheme

/**
 * 用 Compose 承载内容的 Fragment 基类。
 *
 * 迁移过渡期使用: 旧 Fragment 改继承本类, 用 ComposeView 承载 [ScreenContent], 界面仍由原
 * ViewPager2/宿主装配, 但内容已是 Compose。原 XML 布局文件保留不删。
 *
 * @author XuShuai
 */
abstract class BaseComposeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                // darkTheme 默认取 isSystemInDarkTheme(), 跟随宿主 AppCompatDelegate 的夜间设置
                AppTheme {
                    ScreenContent()
                }
            }
        }
    }

    @Composable
    protected abstract fun ScreenContent()
}