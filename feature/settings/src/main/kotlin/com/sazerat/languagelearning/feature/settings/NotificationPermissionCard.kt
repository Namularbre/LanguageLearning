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
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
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
 * What it is for: the daily reminder to practise (reminder/DailyReminder.kt in :app).
 * If the user refuses, the app works the same, only without the reminder.
 *
 * The flow:
 * 1. We explain why before asking (this card), instead of asking at launch.
 * 2. "Allow" opens the system dialog.
 * 3. If the user refused and Android no longer shows the dialog (refused twice), the only way back is
 *    the system settings: the second button opens them.
 *
 * Below, the hour of the reminder: "-" and "+" move it by one hour (23 h + 1 = 0 h).
 */
@Composable
internal fun NotificationPermissionCard(reminderHour: Int, onReminderHourChange: (Int) -> Unit) {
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
            ReminderHourRow(reminderHour, onReminderHourChange)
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

@Composable
private fun ReminderHourRow(hour: Int, onHourChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.feature_settings_reminder_hour, hour),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        // `(hour + 23) % 24` = one hour earlier, going from 0 h back to 23 h.
        OutlinedButton(onClick = { onHourChange((hour + 23) % 24) }) { Text("−") }
        OutlinedButton(onClick = { onHourChange((hour + 1) % 24) }) { Text("+") }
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
