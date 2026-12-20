package com.gramirez.games.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.gramirez.games.ui.theme.GuessHit
import com.gramirez.games.ui.theme.GuessMiss
import com.gramirez.games.viewmodel.GuessViewModel

@Preview(showBackground = true)
@Composable
fun GuessScreen(
    navController: NavController = rememberNavController(),
    viewModel: GuessViewModel = GuessViewModel()
){
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
       OutlinedTextField(
           value = viewModel.inputNumber.value,
           onValueChange = {
               viewModel.inputNumber.value = it
           },
           label = {
               Text(text = "Give me a number!")
           },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number
            )
       )

       viewModel.errorMessage.value?.let {
           Text(text = it, color = Color.Red)
       }

        Button(
            onClick = viewModel::verify,
            modifier = Modifier.padding(15.dp)
        ){
            Text(text = "Try!")
        }

        if (viewModel.isLoading.value) {
            CircularProgressIndicator()
        }

        GuessResult(viewModel)
    }



}

/**
 * El mensaje entra con desvanecido y escala, cambia de color según acierto o fallo,
 * y da un pulso de rebote solo cuando el usuario acierta.
 */
@Composable
private fun GuessResult(viewModel: GuessViewModel) {
    val resultText = viewModel.result.value
    val isHit = viewModel.resultIsHit.value

    AnimatedVisibility(
        visible = resultText != null,
        enter = fadeIn(tween(durationMillis = 250)) + scaleIn(
            initialScale = 0.6f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ),
        exit = fadeOut(tween(durationMillis = 150)) +
                scaleOut(targetScale = 0.9f, animationSpec = tween(durationMillis = 150))
    ) {
        val pulse = remember { Animatable(1f) }

        val resultColor by animateColorAsState(
            targetValue = if (isHit) GuessHit else GuessMiss,
            animationSpec = tween(durationMillis = 400),
            label = "resultColor"
        )

        LaunchedEffect(resultText) {
            if (isHit) {
                pulse.snapTo(1f)
                pulse.animateTo(1.25f, animationSpec = tween(durationMillis = 120))
                pulse.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
        }

        Text(
            text = resultText.orEmpty(),
            color = resultColor,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(15.dp)
                .graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                }
        )
    }
}
