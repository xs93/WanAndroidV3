package com.github.xs93.wan.navigator.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.navigator.compose.SeriesScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 体系Fragment
 *
 * @author XuShuai
 * @version v1.0
 * @date 2024/8/7 15:06
 * @email 466911254@qq.com
 *
 * 已由 Compose 版 [SeriesScreen] 承载, 原 fragment_navigator_child_series.xml 保留但不再被 inflate。
 */
@AndroidEntryPoint
class SeriesFragment : BaseComposeFragment() {

    companion object {
        fun newInstance(): SeriesFragment {
            return SeriesFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        SeriesScreen()
    }
}
