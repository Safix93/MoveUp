package com.moveup.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.BuildConfig
import com.moveup.app.data.ThemeMode
import com.moveup.app.i18n.AppLanguage
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel

@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit, onManageExercises: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val s = settings ?: return
    val context = LocalContext.current

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) }
            Text(tr("Réglages", "Settings"), style = MaterialTheme.typography.headlineMedium)
        }

        Group(tr("Entraînement", "Training")) {
            SettingRow(
                Icons.Outlined.FitnessCenter, tr("Exercices", "Exercises"),
                tr("Voir, créer ou supprimer vos exercices", "View, create or delete your exercises"),
                onClick = onManageExercises,
            )
        }

        Group(tr("Apparence", "Appearance")) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Outlined.DarkMode)
                Spacer(Modifier.width(14.dp))
                Text(tr("Thème", "Theme"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            val modes = listOf(ThemeMode.SYSTEM to tr("Système", "System"), ThemeMode.LIGHT to tr("Clair", "Light"), ThemeMode.DARK to tr("Sombre", "Dark"))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                modes.forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = s.themeMode == mode,
                        onClick = { vm.setTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                    ) { Text(label) }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Outlined.Language)
                Spacer(Modifier.width(14.dp))
                Text(tr("Langue", "Language"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            val languages = listOf(
                AppLanguage.SYSTEM to tr("Système", "System"),
                AppLanguage.FR to "Français",
                AppLanguage.EN to "English",
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                languages.forEachIndexed { i, (language, label) ->
                    SegmentedButton(
                        selected = s.language == language,
                        onClick = { vm.setLanguage(language) },
                        shape = SegmentedButtonDefaults.itemShape(i, languages.size),
                    ) { Text(label) }
                }
            }
        }

        Group(tr("À propos", "About")) {
            SettingRow(Icons.Outlined.Policy, tr("Confidentialité", "Privacy"), tr("Vos séances restent sur votre téléphone : pas de compte, pas de publicité, pas de connexion Internet.", "Your workouts stay on your phone: no account, no ads, no internet connection."))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingRow(Icons.Outlined.Code, tr("Code source et mises à jour", "Source code and updates"), tr("Nouvelles versions sur GitHub", "New versions on GitHub"), onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.REPO_URL))) }
            })
        }

        Text(
            tr("MoveUp ${BuildConfig.VERSION_NAME} · Gratuit et sans publicité", "MoveUp ${BuildConfig.VERSION_NAME} · Free and ad-free"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(72.dp))
    }
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column { content() }
        }
    }
}

@Composable
private fun IconBox(icon: ImageVector) {
    Box(
        Modifier.size(38.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val base = Modifier.fillMaxWidth()
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        trailing?.invoke()
    }
}
