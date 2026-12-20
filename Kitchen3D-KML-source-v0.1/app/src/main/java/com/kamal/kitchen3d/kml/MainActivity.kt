package com.kamal.kitchen3d.kml

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kamal.kitchen3d.kml.ui.KitchenApp
import com.kamal.kitchen3d.kml.ui.KitchenViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("kml", Context.MODE_PRIVATE)
        // "welcome-seen" flag: the Welcome dialog is only shown on first launch.
        val firstLaunch = !prefs.getBoolean("welcomeSeen", false)
        setContent {
            val vm: KitchenViewModel = viewModel()
            KitchenApp(
                vm = vm,
                showWelcomeInitially = firstLaunch && savedInstanceState == null,
                onWelcomeSeen = { prefs.edit().putBoolean("welcomeSeen", true).apply() }
            )
        }
    }
}
