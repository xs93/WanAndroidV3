package com.github.xs93.wan.navigator.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.navigator.compose.TutorialScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 *
 *
 * @author XuShuai
 * @version v1.0
 * @date 2024/8/7 15:20
 * @email 466911254@qq.com
 *
 * 已由 Compose 版 [TutorialScreen] 承载, 原 fragment_navigator_child_tutorial.xml 保留但不再被 inflate。
 */
@AndroidEntryPoint
class TutorialFragment : BaseComposeFragment() {

    companion object {
        fun newInstance(): TutorialFragment {
            return TutorialFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        TutorialScreen()
    }
}
