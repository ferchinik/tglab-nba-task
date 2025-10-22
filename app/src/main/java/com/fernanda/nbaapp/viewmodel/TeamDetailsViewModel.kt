package com.fernanda.nbaapp.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernanda.nbaapp.data.Game
import com.fernanda.nbaapp.data.RetrofitInstance
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class TeamDetailsUiState(
    val games: List<Game> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class TeamDetailsViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = mutableStateOf(TeamDetailsUiState())
    val uiState: State<TeamDetailsUiState> = _uiState

    private val teamId: Int = checkNotNull(savedStateHandle["teamId"])
    private var currentPage = 1
    private var canPaginate = true

    init {
        loadGames()
    }

    fun loadGames() {
        if (_uiState.value.isLoading || !canPaginate) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                delay(1200L)
                val response = RetrofitInstance.api.getGamesForTeam(
                    teamId = teamId,
                    page = currentPage
                )

                canPaginate = response.meta.nextPage != null

                val combinedGames = _uiState.value.games + response.data
                val uniqueGames = combinedGames.distinctBy { it.id }

                _uiState.value = _uiState.value.copy(
                    games = uniqueGames,
                    isLoading = false
                )
                if (canPaginate) {
                    currentPage++
                }

            } catch (e: HttpException) {
                val errorMsg = if (e.code() == 429) {
                    "Muitas requisições. Por favor, aguarde um minuto."
                } else {
                    "Falha ao buscar jogos: ${e.message()}"
                }
                _uiState.value = _uiState.value.copy(error = errorMsg, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Falha ao buscar jogos: ${e.message}",
                    isLoading = false
                )
            }
        }
    }
}