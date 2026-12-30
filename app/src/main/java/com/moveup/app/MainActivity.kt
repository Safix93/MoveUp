package com.moveup.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.moveup.app.data.ThemeMode
import com.moveup.app.i18n.I18n
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.MoveUpRoot
import com.moveup.app.ui.theme.MoveUpTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Garde l'écran de démarrage tant que les préférences ne sont pas chargées
        splash.setKeepOnScreenCondition { vm.settings.value == null }
        enableEdgeToEdge()

        // Langue choisie dans les Réglages
        lifecycleScope.launch {
            vm.settings.collect { s -> s?.let { I18n.apply(it.language) } }
        }

        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings?.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                else -> systemDark
            }
            MoveUpTheme(darkTheme = dark) { MoveUpRoot(vm) }
        }
    }
}
