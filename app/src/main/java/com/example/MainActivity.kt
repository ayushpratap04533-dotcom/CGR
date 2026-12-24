package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.OrderRepository
import com.example.data.SettingsStore
import com.example.data.WholesaleDatabase
import com.example.ui.WholesaleFlowApp
import com.example.ui.WholesaleViewModel
import com.example.ui.theme.WholesaleFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = WholesaleDatabase.getInstance(applicationContext)
        val repository = OrderRepository(database.orderDao())
        val settingsStore = SettingsStore(applicationContext)
        val factory = WholesaleViewModel.Factory(repository, settingsStore)
        val viewModel = ViewModelProvider(this, factory)[WholesaleViewModel::class.java]

        setContent {
            WholesaleFlowTheme {
                WholesaleFlowApp(viewModel = viewModel)
            }
        }
    }
}
