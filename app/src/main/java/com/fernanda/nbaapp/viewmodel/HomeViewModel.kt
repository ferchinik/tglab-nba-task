package com.fernanda.nbaapp.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernanda.nbaapp.data.RetrofitInstance
import com.fernanda.nbaapp.data.Team
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

enum class SortType(val displayName: String) {
    BY_NAME("Name"),
    BY_CITY("City"),
    BY_CONFERENCE("Conference")
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val teams: List<Team>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
class HomeViewModel : ViewModel() {

    private val _uiState = mutableStateOf<HomeUiState>(HomeUiState.Loading)
    val uiState: State<HomeUiState> = _uiState
    private val _sortType = mutableStateOf(SortType.BY_NAME)
    val sortType: State<SortType> = _sortType

    init {
        fetchTeams()
    }
    private fun fetchTeams() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                delay(500)
                val response = RetrofitInstance.api.getAllTeams()
                val sortedTeams = response.data.sortedBy { it.fullName }
                _uiState.value = HomeUiState.Success(sortedTeams)
            } catch (e: HttpException) {
                val errorMsg = if (e.code() == 429) {
                    "Muitas requisições. Por favor, aguarde um minuto."
                } else {
                    "Falha ao buscar times: ${e.message()}"
                }
                _uiState.value = HomeUiState.Error(errorMsg)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error("Falha ao buscar times: ${e.message}")
            }
        }
    }
    fun sortTeams(newSortType: SortType) {
        _sortType.value = newSortType

        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            val teams = currentState.teams
            val sortedTeams = when (newSortType) {
                SortType.BY_NAME -> teams.sortedBy { it.fullName }
                SortType.BY_CITY -> teams.sortedBy { it.city }
                SortType.BY_CONFERENCE -> teams.sortedBy { it.conference }
            }
            _uiState.value = currentState.copy(teams = sortedTeams)
        }
    }
}
