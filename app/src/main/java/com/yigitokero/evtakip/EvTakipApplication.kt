package com.yigitokero.evtakip

import android.app.Application
import com.yigitokero.evtakip.notifications.NotificationHelper
import com.yigitokero.evtakip.notifications.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class EvTakipApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        applicationScope.launch {
            container.templateRepository.ensureSeeded()
        }
        NotificationScheduler.ensureDaily(this)
        NotificationScheduler.runImmediateCheck(this)
    }
}
