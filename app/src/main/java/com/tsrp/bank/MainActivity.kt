package com.tsrp.bank

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsrp.bank.navigation.AppNavGraph
import com.tsrp.bank.security.ScreenshotProtector
import com.tsrp.bank.security.SessionManager
import com.tsrp.bank.ui.theme.TSRPBankTheme
import com.tsrp.bank.viewmodel.AppSettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var screenshotProtector: ScreenshotProtector
    @Inject lateinit var sessionManager: SessionManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash BEFORE super.onCreate
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Block screenshots / recents preview on sensitive screens.
        screenshotProtector.applySecureFlag(this)

        splash.setKeepOnScreenCondition { false }

        // Touch session on resume and schedule idle-check.
        scope.launch { sessionManager.touch() }

        setContent {
            val settingsVm: AppSettingsViewModel = hiltViewModel()
            val state by settingsVm.state.collectAsState()

            TSRPBankTheme(
                themeMode = state.themeMode,
                language = state.language
            ) {
                AppNavGraph(settingsVm = settingsVm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        scope.launch {
            if (sessionManager.isExpired()) sessionManager.clear()
            else sessionManager.touch()
        }
    }

    override fun onDestroy() {
        screenshotProtector.clearSecureFlag(this)
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !hasFocus) {
            // re-apply when returning to foreground
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }
}