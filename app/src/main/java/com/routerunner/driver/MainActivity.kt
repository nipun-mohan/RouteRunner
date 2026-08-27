package com.routerunner.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.routerunner.driver.presentation.DriverViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RouteRunnerApp() }
    }
}

@Composable
fun RouteRunnerApp(vm: DriverViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    RouteRunnerTheme {
        if (!state.signedIn) LoginScreen(state.loginError, vm::onSignIn) else DriverNavigation(vm, state)
    }
}
