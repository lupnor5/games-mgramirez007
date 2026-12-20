package com.gramirez.games.screen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.gramirez.games.notifications.NotificationsHelper
import com.gramirez.games.ui.theme.LotteryBall
import com.gramirez.games.viewmodel.LotteryViewModel
import kotlinx.coroutines.delay

private const val BALL_STAGGER_MILLIS = 140L

@Preview(showBackground = true)
@Composable
fun LotteryScreen(
    navController: NavController = rememberNavController(),
    viewModel: LotteryViewModel = LotteryViewModel()
){
    val context = LocalContext.current
    val drawCount = viewModel.drawCount.value

    // El ViewModel no tiene Context, así que la notificación se publica desde aquí.
    LaunchedEffect(drawCount) {
        val combination = viewModel.takePendingNotification()
        if (combination != null) {
            NotificationsHelper.showLotteryNumbers(context, combination)
        }
    }

    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (viewModel.isLoading.value) {
            CircularProgressIndicator()
        } else {
          Button(
              onClick = viewModel::generateNumbers
          ) {
              Text("Generate numbers!")
          }

          viewModel.errorMessage.value?.let{
              Text(text = it, color = Color.Red)
          }

          if (viewModel.numbers.isNotEmpty()) {
            // Row en lugar de LazyRow: el reciclado de LazyRow destruiría el estado de
            // la animación de cada esfera al moverse fuera de pantalla.
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .padding(top = 15.dp)
                    // Por si el sorteo trae más números de los que caben en pantalla ancha.
                    .horizontalScroll(rememberScrollState())
            ) {
                viewModel.numbers.forEachIndexed { index, number ->
                    // La clave incluye el sorteo, así cada sorteo vuelve a animar desde cero.
                    key(drawCount, index) {
                        LotteryBallItem(index = index, number = number)
                    }
                }
            }
          }

        }
    }
}

/** Esfera que aparece con su turno: retardo por posición, rebote por escala y desvanecido. */
@Composable
private fun LotteryBallItem(index: Int, number: Int) {
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(index) {
        delay(index * BALL_STAGGER_MILLIS)
        revealed = true
    }

    val ballScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.2f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ballScale"
    )

    val ballAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "ballAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = ballScale
                scaleY = ballScale
                alpha = ballAlpha
            }
            .background(
                color = LotteryBall,
                shape = CircleShape
            )
    ) {
        Text(
            text = number.toString(),
            color = Color.White,
            fontWeight = FontWeight.Black
        )
    }
}
