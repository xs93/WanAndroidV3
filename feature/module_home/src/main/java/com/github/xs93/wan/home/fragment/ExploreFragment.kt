package com.github.xs93.wan.home.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.home.compose.ExploreScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 首页Fragment
 *
 * @author XuShuai
 * @version v1.0
 * @date 2023/5/22 14:23
 * @email 466911254@qq.com
 *
 * 已由 Compose 版 [ExploreScreen] 承载, 原 home_fragment_explore.xml 保留但不再被 inflate。
 */
@AndroidEntryPoint
class ExploreFragment : BaseComposeFragment() {
    companion object {
        fun newInstance(): ExploreFragment {
            return ExploreFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        ExploreScreen()
    }
}
