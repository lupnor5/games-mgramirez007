package com.gramirez.games

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.gramirez.games.navigation.GameNavigation
import com.gramirez.games.notifications.NotificationsHelper
import com.gramirez.games.ui.theme.GamesTheme

class MainActivity : ComponentActivity() {

    // Estado observable: cuando cambia, GameNavigation navega al destino del deep link.
    private var deepLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationsHelper.createChannels(this)
        deepLink = intent?.dataString

        setContent {
            GamesTheme {
                GameNavigation(
                    deepLink = deepLink,
                    onDeepLinkHandled = { deepLink = null }
                )
            }
        }
    }

    // launchMode="singleTop": con la app ya abierta, la notificación llega aquí.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLink = intent.dataString
    }
}
