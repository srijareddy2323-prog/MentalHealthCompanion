package srijareddy.s3612607.mentalhealthcompanion.reminders

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import srijareddy.s3612607.mentalhealthcompanion.DailyReminderManager
import java.util.Locale

@Composable
fun ReminderSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val reminders = remember {
        mutableStateListOf(
            *DailyReminderManager.types.map { type ->
                ReminderRowState(
                    type = type,
                    enabled = DailyReminderManager.isEnabled(context, type),
                    hour = DailyReminderManager.getHour(context, type),
                    minute = DailyReminderManager.getMinute(context, type)
                )
            }.toTypedArray()
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // User can enable a reminder after granting notification permission.
        }

    Scaffold(
        containerColor = Color(0xFFF5F7F4),
        topBar = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TextButton(onClick = onBack) {
                    Text("← Home", color = Color(0xFF567562))
                }
                Text(
                    "Reminders",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25332D)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Choose gentle daily reminders for the habits you want to build.",
                color = Color(0xFF78827C)
            )

            if (Build.VERSION.SDK_INT >= 33) {
                Button(
                    onClick = {
                        notificationPermissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Allow notifications")
                }
            }

            reminders.forEachIndexed { index, state ->
                ReminderSettingCard(
                    context = context,
                    state = state,
                    onEnabledChange = { enabled ->
                        if (enabled && !hasNotificationPermission(context)) {
                            if (Build.VERSION.SDK_INT >= 33) {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        } else {
                            DailyReminderManager.setEnabled(context, state.type, enabled)
                            reminders[index] = state.copy(enabled = enabled)
                        }
                    },
                    onTimeChange = { hour, minute ->
                        DailyReminderManager.setTime(context, state.type, hour, minute)
                        reminders[index] = state.copy(hour = hour, minute = minute)
                    }
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                "Reminders are scheduled daily at the time you choose. You can turn them off here.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF78827C)
            )
        }
    }
}

private data class ReminderRowState(
    val type: DailyReminderManager.ReminderType,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

@Composable
private fun ReminderSettingCard(
    context: Context,
    state: ReminderRowState,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    state.type.title,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(
                    String.format(Locale.getDefault(), "%02d:%02d", state.hour, state.minute),
                    color = Color(0xFF567562)
                )
                TextButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> onTimeChange(hour, minute) },
                            state.hour,
                            state.minute,
                            false
                        ).show()
                    }
                ) {
                    Text("Change time")
                }
            }
            Switch(
                checked = state.enabled,
                onCheckedChange = onEnabledChange
            )
        }
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    return Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
}