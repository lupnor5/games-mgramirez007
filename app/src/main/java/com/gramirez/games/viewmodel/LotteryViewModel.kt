package com.gramirez.games.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramirez.games.network.APIClient
import com.gramirez.games.network.GameService
import kotlinx.coroutines.launch

class LotteryViewModel : ViewModel() {
    private val lotteryService = APIClient.retrofit.create(GameService::class.java)

    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    // SnapshotStateList: con mutableListOf normal Compose no se entera de los cambios.
    val numbers = mutableStateListOf<Int>()

    // Contador de sorteos: reanima las esferas y re-dispara la notificación aunque
    // los números se repitan.
    val drawCount = mutableStateOf(0)

    private var notifiedDraw = 0

    /**
     * Devuelve la combinación una sola vez por sorteo. El ViewModel vive en la navegación,
     * así que sin este control la notificación volvería a publicarse al regresar a la pantalla.
     */
    fun takePendingNotification(): List<Int>? {
        val drawn = drawCount.value
        if (drawn == 0 || drawn == notifiedDraw) return null

        notifiedDraw = drawn
        return numbers.toList()
    }

    fun generateNumbers () {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {

                val result = lotteryService.generateNumbers()
                numbers.clear()
                numbers.addAll(result)
                drawCount.value += 1
            } catch(e: Exception) {
                errorMessage.value = e.message ?: "Something went wrong when generating numbers!"
            } finally {
                isLoading.value = false
            }
        }
    }
}
