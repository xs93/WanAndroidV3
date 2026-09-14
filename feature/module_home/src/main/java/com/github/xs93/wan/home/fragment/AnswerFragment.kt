package com.github.xs93.wan.home.fragment

import androidx.compose.runtime.Composable
import com.github.xs93.ui.compose.base.BaseComposeFragment
import com.github.xs93.wan.home.compose.AnswerScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 问答Fragment
 *
 * @author XuShuai
 *
 * 已由 Compose 版 [AnswerScreen] 承载, 原 home_fragment_answer.xml 保留但不再被 inflate。
 */
@AndroidEntryPoint
class AnswerFragment : BaseComposeFragment() {
    companion object {
        fun newInstance(): AnswerFragment {
            return AnswerFragment()
        }
    }

    @Composable
    override fun ScreenContent() {
        AnswerScreen()
    }
}
