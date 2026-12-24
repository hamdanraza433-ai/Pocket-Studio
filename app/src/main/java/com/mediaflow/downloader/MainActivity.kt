package com.mediaflow.downloader

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaflow.downloader.theme.PocketStudioTheme
import com.mediaflow.downloader.ui.home.HomeViewModel

class MainActivity : ComponentActivity() {

    private val sharedUrlState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleShareIntent(intent)

        // No artificial splash delay: the system splash (themes.xml /
        // splash_background) hands straight over to the first frame.
        // Notification permission is NOT requested on launch; it is
        // requested at first download instead.
        setContent {
            val prefs = remember { getSharedPreferences("mediaflow_settings", Context.MODE_PRIVATE) }
            var themePref by remember {
                mutableStateOf(prefs.getString("app_theme", "System Default") ?: "System Default")
            }
            var dynamicColorPref by remember {
                mutableStateOf(prefs.getBoolean("dynamic_color", false))
            }

            DisposableEffect(prefs) {
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
                    if (key == "app_theme") {
                        themePref = sp.getString("app_theme", "System Default") ?: "System Default"
                    }
                    if (key == "dynamic_color") {
                        dynamicColorPref = sp.getBoolean("dynamic_color", false)
                    }
                }
                prefs.registerOnSharedPreferenceChangeListener(listener)
                onDispose {
                    prefs.unregisterOnSharedPreferenceChangeListener(listener)
                }
            }

            val darkTheme = when (themePref) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme()
            }

            PocketStudioTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColorPref
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val homeViewModel: HomeViewModel = viewModel()
                    MainNavigation(
                        initialSharedUrl = sharedUrlState.value,
                        homeViewModel = homeViewModel
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
            val url = extractUrl(sharedText)
            if (!url.isNullOrBlank()) {
                sharedUrlState.value = url
            }
        }
    }

    private fun extractUrl(text: String): String? {
        val urlRegex = Regex("""https?://[^\s<>"{}|\\^`]+""")
        return urlRegex.find(text)?.value
    }
}
