package com.jgd.carapp

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.jgd.carapp.data.CarServiceLocator
import com.jgd.carapp.data.VehicleSignalRepository
import com.jgd.carapp.ui.dashboard.DashboardScreen
import com.jgd.carapp.ui.dashboard.DashboardViewModel
import com.jgd.carapp.ui.dashboard.DashboardViewModelFactory
import com.jgd.carapp.ui.theme.CarDashboardTheme

class MainActivity : ComponentActivity() {

    private val serviceLocator by lazy { CarServiceLocator(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // AAOS manages system bars itself — never call hide() on system insets.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // 1. Try to connect to VHAL via CarPropertyManager.
        //    Returns null on emulators without VHAL — repository falls back to simulation.
        val carPropertyManager = serviceLocator.connect()

        // 2. Build the repository with whatever source is available.
        val repository = VehicleSignalRepository(carPropertyManager)

        // 3. Create the ViewModel with the repository injected.
        val factory = DashboardViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        setContent {
            CarDashboardTheme {
                DashboardScreen(vm = viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceLocator.disconnect()
    }
}
