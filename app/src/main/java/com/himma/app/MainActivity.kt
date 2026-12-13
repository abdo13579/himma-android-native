package com.himma.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.core.datastore.UserPreferencesRepository
import com.himma.app.core.locale.LocaleHelper
import com.himma.app.core.theme.HimmaTheme
import com.himma.app.features.shell.HimmaRootNavHost
import com.himma.app.service.RestTimerForegroundService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    private var openActiveWorkoutSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleRestTimerIntent(intent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val currentDisplay = display
            val activeMode = currentDisplay?.mode
            val candidates = if (activeMode != null) {
                currentDisplay.supportedModes.filter {
                    it.physicalWidth == activeMode.physicalWidth &&
                        it.physicalHeight == activeMode.physicalHeight
                }
            } else {
                currentDisplay?.supportedModes?.toList().orEmpty()
            }
            candidates.maxByOrNull { it.refreshRate }?.let { maxMode ->
                val attrs = window.attributes
                attrs.preferredDisplayModeId = maxMode.modeId
                window.attributes = attrs
            }
        }

        var isReady by mutableStateOf(false)
        splashScreen.setKeepOnScreenCondition { !isReady }

        setContent {
            val prefs by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = null,
            )

            LaunchedEffect(prefs != null) {
                if (prefs != null) {
                    isReady = true
                }
            }

            prefs?.let { currentPrefs ->
                LaunchedEffect(currentPrefs.language) {
                    LocaleHelper.applyLanguage(currentPrefs.language)
                }

                HimmaTheme(
                    themeMode = currentPrefs.themeMode,
                    useDynamicColor = currentPrefs.useDynamicColor,
                    language = currentPrefs.language,
                ) {
                    HimmaRootNavHost(
                        onboardingCompleted = currentPrefs.onboardingCompleted,
                        animationsEnabled = currentPrefs.animationsEnabled,
                        openActiveWorkoutSignal = openActiveWorkoutSignal,
                        onActiveWorkoutIntentHandled = { openActiveWorkoutSignal = 0 },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRestTimerIntent(intent)
    }

    private fun handleRestTimerIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(RestTimerForegroundService.EXTRA_OPEN_ACTIVE_WORKOUT, false) == true) {
            intent.removeExtra(RestTimerForegroundService.EXTRA_OPEN_ACTIVE_WORKOUT)
            openActiveWorkoutSignal += 1
        }
    }
}
