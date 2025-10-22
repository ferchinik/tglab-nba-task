package com.fernanda.nbaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.fernanda.nbaapp.data.ApiService
import com.fernanda.nbaapp.data.Game
import com.fernanda.nbaapp.data.GameTeam
import com.fernanda.nbaapp.data.GamesResponse
import com.fernanda.nbaapp.data.MetaData
import com.fernanda.nbaapp.data.RetrofitInstance
import com.fernanda.nbaapp.viewmodel.TeamDetailsViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@ExperimentalCoroutinesApi
class TeamDetailsViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    @get:Rule
    val mainCoroutineRule = MainCoroutineRule(testDispatcher)

    private lateinit var mockApiService: ApiService
    private lateinit var viewModel: TeamDetailsViewModel
    private lateinit var savedStateHandle: SavedStateHandle

    private val testTeamId = 1
    private val gamePage1 = Game(1, GameTeam(1, "Lakers"), GameTeam(2, "Celtics"), 100, 90)
    private val metaPage1 = MetaData(nextPage = 2) // Indica que há uma próxima página
    private val responsePage1 = GamesResponse(listOf(gamePage1), metaPage1)

    private val gamePage2 = Game(2, GameTeam(1, "Lakers"), GameTeam(3, "Bulls"), 110, 105)
    private val metaPage2 = MetaData(nextPage = null) // Indica que é a última página
    private val responsePage2 = GamesResponse(listOf(gamePage2), metaPage2)

    @Before
    fun setUp() {
        mockApiService = mockk()
        mockkObject(RetrofitInstance)
        coEvery { RetrofitInstance.api } returns mockApiService

        savedStateHandle = SavedStateHandle(mapOf("teamId" to testTeamId))
        coEvery {
            mockApiService.getGamesForTeam(teamId = testTeamId, page = 1)
        } returns responsePage1
        coEvery {
            mockApiService.getGamesForTeam(teamId = testTeamId, page = 2)
        } returns responsePage2
    }

    @Test
    fun `init - carrega a primeira página de jogos com sucesso`() = runTest {
        viewModel = TeamDetailsViewModel(savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.games.size)
        assertEquals(1, state.games[0].id)
        assertNull(state.error)
        coVerify(exactly = 1) { mockApiService.getGamesForTeam(testTeamId, 1) }
    }

    @Test
    fun `loadGames - carrega a segunda página (paginação) com sucesso`() = runTest {
        viewModel = TeamDetailsViewModel(savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.games.size)

        viewModel.loadGames()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.games.size)
        assertEquals(1, state.games[0].id)
        assertEquals(2, state.games[1].id)
        assertNull(state.error)

        coVerify(exactly = 1) { mockApiService.getGamesForTeam(testTeamId, 2) }
    }

    @Test
    fun `loadGames - para de carregar quando não há mais páginas`() = runTest {
        viewModel = TeamDetailsViewModel(savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.loadGames()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.games.size)

        viewModel.loadGames()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.games.size)
        assertFalse(viewModel.uiState.value.isLoading)
        coVerify(exactly = 0) { mockApiService.getGamesForTeam(testTeamId, 3) }
    }

    @Test
    fun `init - falha ao carregar com erro 429`() = runTest {
        val httpException = HttpException(Response.error<Any>(429, mockk(relaxed = true)))
        coEvery {
            mockApiService.getGamesForTeam(teamId = testTeamId, page = 1)
        } throws httpException

        viewModel = TeamDetailsViewModel(savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.games.isEmpty())
        assertEquals(
            "Muitas requisições. Por favor, aguarde um minuto.",
            state.error
        )
    }
}