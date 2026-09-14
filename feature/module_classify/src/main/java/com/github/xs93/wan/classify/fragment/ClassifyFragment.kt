package com.github.xs93.wan.classify.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.classify.compose.ClassifyScreen
import com.github.xs93.wan.router.PageRouterPath
import com.therouter.router.Route

/**
 *
 *
 * @author XuShuai
 * @version v1.0
 * @date 2023/5/22 14:24
 * @email 466911254@qq.com
 *
 * 已由 Compose 版 [ClassifyScreen] 承载, 原 fragment_classify.xml 保留但不再被 inflate。
 */
@Route(path = PageRouterPath.FRAGMENT_CLASSIFY)
class ClassifyFragment : BaseComposeFragment() {

    companion object {
        fun newInstance(): ClassifyFragment {
            return ClassifyFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        ClassifyScreen()
    }
}
