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
import com.routerunner.driver.presentation.OnboardingStep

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
        when {
            state.signedIn -> DriverNavigation(vm, state)
            state.onboardingStep == OnboardingStep.SPLASH -> SplashScreen(vm::finishSplash)
            state.onboardingStep == OnboardingStep.LANGUAGE -> LanguageScreen(vm::selectLanguage)
            state.onboardingStep == OnboardingStep.INDUSTRY -> IndustryScreen(state.language, vm::selectIndustry, vm::onboardingBack)
            state.onboardingStep == OnboardingStep.PHONE -> MobileLoginScreen(state.language, state.loginError, vm::requestOtp, vm::onboardingBack)
            state.onboardingStep == OnboardingStep.OTP -> OtpScreen(state.language, state.mobileNumber, state.loginError, vm::verifyOtp, vm::onboardingBack)
            else -> MobileLoginScreen(state.language, state.loginError, vm::requestOtp, vm::onboardingBack)
        }
    }
}
