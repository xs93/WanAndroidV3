package com.github.xs93.wan.home.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.home.compose.SquareScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 广场Fragment
 *
 * @author XuShuai
 *
 * 已由 Compose 版 [SquareScreen] 承载, 原 home_fragment_square.xml 保留但不再被 inflate。
 */
@AndroidEntryPoint
class SquareFragment : BaseComposeFragment() {
    companion object {
        fun newInstance(): SquareFragment {
            return SquareFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        SquareScreen()
    }
}
