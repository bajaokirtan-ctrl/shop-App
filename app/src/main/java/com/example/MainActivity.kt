package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.notifications.LocalNotificationHelper
import com.example.notifications.NotificationLaunchPayload
import com.example.ui.navigation.SpiritualShopApp
import com.example.ui.theme.TheSpiritualShopTheme

class MainActivity : ComponentActivity() {
    private val notificationLaunchState = mutableStateOf(NotificationLaunchPayload())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeNotificationIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            TheSpiritualShopTheme {
                SpiritualShopApp(notificationLaunchPayload = notificationLaunchState.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeNotificationIntent(intent)
    }

    private fun consumeNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(LocalNotificationHelper.EXTRA_OPEN_NOTIFICATIONS, false) == true) {
            val current = notificationLaunchState.value
            notificationLaunchState.value = NotificationLaunchPayload(
                sequence = current.sequence + 1,
                notificationId = intent.getStringExtra(LocalNotificationHelper.EXTRA_NOTIFICATION_ID).orEmpty(),
                title = intent.getStringExtra(LocalNotificationHelper.EXTRA_NOTIFICATION_TITLE).orEmpty(),
                message = intent.getStringExtra(LocalNotificationHelper.EXTRA_NOTIFICATION_MESSAGE).orEmpty(),
                category = intent.getStringExtra(LocalNotificationHelper.EXTRA_NOTIFICATION_CATEGORY).orEmpty()
            )
            intent.removeExtra(LocalNotificationHelper.EXTRA_OPEN_NOTIFICATIONS)
        }
    }
}
