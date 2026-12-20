package com.gramirez.games.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.gramirez.games.R
import com.gramirez.games.notifications.NotificationsHelper
import com.gramirez.games.viewmodel.HoroscopeViewModel


@Preview(showBackground = true)
@Composable
fun HoroscopeScreen(
    navController: NavController = rememberNavController(),
    viewModel: HoroscopeViewModel = HoroscopeViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        OutlinedTextField(
            value = viewModel.inputNumber.value,
            onValueChange = {
                viewModel.inputNumber.value = it
            },
            label = {
                Text(text = "Give me a number")
            },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number
            )
        )

        viewModel.errorMessage.value?.let {
            Text(text = it, color = Color.Red)
        }

        Button(
            onClick = viewModel::findContent,
            modifier = Modifier.padding(15.dp)
        ) {
            Text(text = "Read")
        }

        HoroscopeReminderSwitch()

        if (viewModel.isLoading.value) {
            CircularProgressIndicator()
        }

        ContentCard(viewModel)

    }

}

/**
 * Programa o cancela el recordatorio diario. El permiso de notificaciones solo se pide
 * donde existe: por debajo de Android 13 no hay que solicitarlo.
 */
@Composable
fun HoroscopeReminderSwitch() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(false) }
    var permissionMissing by remember { mutableStateOf(false) }
    var touched by remember { mutableStateOf(false) }

    val requestPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        enabled = granted
        permissionMissing = !granted

        if (granted) {
            NotificationsHelper.scheduleDailyReminder(context)
        }
    }

    // El estado se lee de WorkManager, no de un campo en memoria: sobrevive al reinicio de la app.
    // La consulta es lenta la primera vez, así que no se pisa una decisión del usuario.
    LaunchedEffect(Unit) {
        val scheduled = NotificationsHelper.isReminderScheduled(context)
        if (!touched) enabled = scheduled
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(
            checked = enabled,
            onCheckedChange = { wantsReminder ->
                touched = true
                permissionMissing = false
                enabled = wantsReminder

                when {
                    !wantsReminder ->
                        NotificationsHelper.cancelDailyReminder(context)

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED ->
                        requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)

                    else ->
                        NotificationsHelper.scheduleDailyReminder(context)
                }
            }
        )

        Text(
            text = stringResource(R.string.horoscope_reminder_switch),
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 8.dp)
        )
    }

    if (permissionMissing) {
        Text(
            text = stringResource(R.string.horoscope_reminder_permission),
            color = Color.Red,
            fontSize = 12.sp
        )
    }
}

@Composable
fun ContentCard(viewModel: HoroscopeViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        viewModel.content.value?.let { content ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .animateContentSize()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Updated just now",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.End),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}