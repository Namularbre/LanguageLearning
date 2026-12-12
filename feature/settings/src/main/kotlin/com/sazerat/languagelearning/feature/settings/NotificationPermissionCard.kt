package com.sazerat.languagelearning.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sazerat.languagelearning.core.ui.component.GlassCard

/**
 * The runtime permission of M2: POST_NOTIFICATIONS ("dangerous" permission since Android 13, so the
 * user must accept it in a system dialog; declaring it in the manifest is not enough).
 *
 * What it is for: a notification when new texts were downloaded (sync/ContentNotifications.kt in :app).
 * If the user refuses, the app works the same, only without this notification.
 *
 * The flow:
 * 1. We explain why before asking (this card), instead of asking at launch.
 * 2. "Allow" opens the system dialog.
 * 3. If the user refused and Android no longer shows the dialog (refused twice), the only way back is
 *    the system settings: the second button opens them.
 */
@Composable
internal fun NotificationPermissionCard() {
    val context = LocalContext.current
    // `remember` keeps the value while the screen is shown (C#/WPF: a field of the view model with
    // INotifyPropertyChanged: changing it redraws the card).
    var granted by remember { mutableStateOf(isNotificationPermissionGranted(context)) }
    var refused by remember { mutableStateOf(false) }

    // Prepares the system dialog. The block runs when the user has answered, with true = allowed.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        granted = isGranted
        refused = !isGranted
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.feature_settings_notifications), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.feature_settings_notifications_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (granted) {
                Text(stringResource(R.string.feature_settings_notifications_on), style = MaterialTheme.typography.bodyMedium)
            } else {
                Button(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text(stringResource(R.string.feature_settings_notifications_allow))
                }
            }
            if (refused) {
                Text(
                    stringResource(R.string.feature_settings_notifications_refused),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = { openNotificationSettings(context) }) {
                    Text(stringResource(R.string.feature_settings_notifications_open_settings))
                }
            }
        }
    }
}

private fun isNotificationPermissionGranted(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/** Opens the notification settings of this app in Android's Settings. */
private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
    intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    context.startActivity(intent)
}
