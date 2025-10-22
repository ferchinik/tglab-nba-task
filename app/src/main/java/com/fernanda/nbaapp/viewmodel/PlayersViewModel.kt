package com.fernanda.nbaapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernanda.nbaapp.data.Player
import com.fernanda.nbaapp.data.RetrofitInstance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class PlayersUiState(
    val players: List<Player> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)

class PlayersViewModel : ViewModel() {

    var uiState by mutableStateOf(PlayersUiState())
        private set

    private var searchJob: Job? = null

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(1200L)

            searchPlayers()
        }
    }

    private fun searchPlayers() {
        val query = uiState.searchQuery
        if (query.length < 2) {
            uiState = uiState.copy(players = emptyList())
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)
            try {
                val response = RetrofitInstance.api.searchPlayers(query)
                uiState = uiState.copy(players = response.data, isLoading = false)
            } catch (e: HttpException) {
                val errorMsg = if (e.code() == 429) {
                    "Muitas requisições. Por favor, aguarde um minuto."
                } else {
                    "Falha ao buscar jogadores: ${e.message()}"
                }
                uiState = uiState.copy(error = errorMsg, isLoading = false)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    error = "Falha ao buscar jogadores: ${e.message}",
                    isLoading = false
                )
            }
        }
    }
}

