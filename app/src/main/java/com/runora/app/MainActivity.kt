package com.runora.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.navigation.RunoraNavHost
import com.runora.app.ui.theme.RunoraTheme

class MainActivity : ComponentActivity() {
    private val container get() = (application as RunoraApplication).container
    private val dayViewModel: DayViewModel by viewModels {
        container.dayViewModelFactory
    }
    private val dateChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            dayViewModel.refreshToday()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            RunoraTheme {
                RunoraNavHost(dayViewModel, container::editorViewModelFactory)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            dateChanges,
            IntentFilter().apply {
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_TIME_TICK)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        dayViewModel.refreshToday()
    }

    override fun onStop() {
        unregisterReceiver(dateChanges)
        super.onStop()
    }
}
