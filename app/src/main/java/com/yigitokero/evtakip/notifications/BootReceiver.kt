package com.yigitokero.evtakip.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yigitokero.evtakip.EvTakipApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val pending = goAsync()
        val app = context.applicationContext as EvTakipApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                NotificationScheduler.ensureDaily(context)
                app.container.reminderRepository.getPending().forEach { reminder ->
                    NotificationScheduler.scheduleCustomReminder(
                        context,
                        reminder.id,
                        reminder.triggerDate,
                    )
                }
            } finally {
                pending.finish()
            }
        }
    }
}
