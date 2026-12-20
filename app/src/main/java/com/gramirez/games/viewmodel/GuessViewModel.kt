package com.gramirez.games.viewmodel

import androidx.compose.runtime.mutableStateOf
import com.gramirez.games.network.APIClient
import com.gramirez.games.network.GameService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class GuessViewModel : ViewModel() {

    private val guessService = APIClient.retrofit.create(GameService::class.java)

    val isLoading = mutableStateOf(false)
    val inputNumber = mutableStateOf("")
    val result = mutableStateOf<String?>(null)
    val errorMessage = mutableStateOf<String?>(null)

    // El servicio devuelve solo texto, así que el acierto se deduce de su contenido.
    val resultIsHit = mutableStateOf(false)

    fun verify() {
        val number = inputNumber.value.toIntOrNull()

        if(number == null) {
            errorMessage.value = "Please enter a valid number (0-10)"
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            // Se limpia antes de la llamada para que el mensaje salga y vuelva a entrar
            // de la animación, aunque el resultado sea idéntico al anterior.
            result.value = null

            try {
                val resNum = guessService.verifyAttempt(number)
                resultIsHit.value = resNum.contains(HIT_MARKER, ignoreCase = true)
                result.value = resNum
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "something went wrong on number verification!"
            } finally {
                isLoading.value = false
            }
        }
    }

    companion object {
        private const val HIT_MARKER = "adivinaste"
    }
}
