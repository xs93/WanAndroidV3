package com.github.xs93.wan.main.service

import com.github.xs93.wan.common.service.IMainService
import com.github.xs93.wan.model.event.MainDrawerOpEvent
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/4/30 17:34
 * @description IMainService现类
 * 
 */
class MainServiceImpl @Inject constructor() : IMainService {

    override val drawerOpEventFlow: SharedFlow<MainDrawerOpEvent>
        field = MutableSharedFlow<MainDrawerOpEvent>(
            replay = 0,
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )

    override fun openDrawer() {
        drawerOpEventFlow.tryEmit(MainDrawerOpEvent(true))
    }

    override fun closeDrawer() {
        drawerOpEventFlow.tryEmit(MainDrawerOpEvent(false))
    }
}