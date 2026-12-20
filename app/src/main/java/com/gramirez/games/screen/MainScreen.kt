package com.gramirez.games.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.gramirez.games.R
import com.gramirez.games.notifications.NotificationsHelper

@Preview(showBackground = true)
@Composable
fun MainScreen(
    navController: NavController = rememberNavController()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
                .align(Alignment.CenterHorizontally),
           horizontalArrangement = Arrangement.SpaceEvenly,
           verticalAlignment = Alignment.CenterVertically
        ) {
            GameOption (
                idRaw = R.raw.lottie_loteria,
                label = "Lottery",
                onclick = {
                    navController.navigate("lottery")
                }
            )
            GameOption (
                idRaw = R.raw.lottie_adivina,
                label = "Guess the number!",
                onclick = {
                    navController.navigate("guess")
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
                .align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameOption (
                idRaw = R.raw.lottie_horoscope,
                label = "horoscope",
                onclick = {
                    navController.navigate("horoscope")
                }
            )
        }

        ReminderDemoButton()
    }
}

/**
 * Publica el recordatorio del horóscopo en el momento. Sirve para enseñar la notificación y su
 * deep link sin tener que esperar a que WorkManager la entregue, porque el sistema no garantiza
 * la hora exacta del disparo.
 */
@Composable
private fun ReminderDemoButton() {
    val context = LocalContext.current
    var blocked by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            blocked = !NotificationsHelper.showDailyReminder(context)
        },
        modifier = Modifier.padding(top = 24.dp)
    ) {
        Text(text = stringResource(R.string.main_try_reminder), fontSize = 16.sp)
    }

    if (blocked) {
        Text(
            text = stringResource(R.string.horoscope_reminder_permission),
            color = Color.Red,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GameOption(
    idRaw : Int = R.raw.lottie_loteria,
    label : String = "Option",
    onclick: () -> Unit = {}
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(idRaw)
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable {
                onclick()
            }
    ) {
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.size(150.dp)
        )

        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}