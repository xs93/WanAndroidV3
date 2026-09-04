package com.github.xs93.wan.main.viewmodel

import com.github.xs93.core.ktx.launcher
import com.github.xs93.ui.base.viewmodel.BaseViewModel
import com.github.xs93.ui.base.viewmodel.IUiAction
import com.github.xs93.ui.base.viewmodel.IUiEvent
import com.github.xs93.ui.base.viewmodel.mviActions
import com.github.xs93.wan.common.service.IMainService
import com.github.xs93.wan.data.respotory.AccountRepository
import com.github.xs93.wan.main.navigation.TabNavigatorImpl
import com.github.xs93.wan.router.di.EntryProviderBuilder
import com.github.xs93.wan.router.di.MainTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * 首页ViewModel
 *
 * @author XuShuai
 * @version v1.0
 * @date 2023/10/7 13:54
 * @email 466911254@qq.com
 */

sealed class MainEvent : IUiEvent {
    data object OpenDrawerEvent : MainEvent()

    data object CloseDrawerEvent : MainEvent()
}

sealed class MainAction : IUiAction {
    data object OpenDrawerAction : MainAction()

    data object CloseDrawerAction : MainAction()

    data object LogoutAction : MainAction()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val mainService: IMainService,
    @MainTab
    val mainTabEntryBuilders: Set<@JvmSuppressWildcards EntryProviderBuilder>,
    val tabNavigator: TabNavigatorImpl,
) : BaseViewModel() {

    val mainEventFlow = mainService.drawerOpEventFlow.map {
        if (it.open) MainEvent.OpenDrawerEvent else MainEvent.CloseDrawerEvent
    }

    val mainActions by mviActions<MainAction> {
        when (it) {
            MainAction.OpenDrawerAction -> mainService.openDrawer()
            MainAction.CloseDrawerAction -> mainService.closeDrawer()
            MainAction.LogoutAction -> logout()
        }
    }

    private fun logout() {
        launcher {
            accountRepository.logout()
        }
    }
}