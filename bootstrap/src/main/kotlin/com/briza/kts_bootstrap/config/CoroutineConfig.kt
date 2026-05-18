package com.briza.kts_bootstrap.config

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.springframework.beans.factory.DisposableBean
import org.springframework.stereotype.Component


@Component
class ApplicationScope : CoroutineScope, DisposableBean {
    // 使用 SupervisorJob 确保子协程异常互不影响
    override val coroutineContext = SupervisorJob() + Dispatchers.IO
    override fun destroy() {
        println("ApplicationScope 已关闭，后台任务已取消")
        coroutineContext.cancel()
    }
}