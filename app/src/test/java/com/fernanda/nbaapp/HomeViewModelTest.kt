package com.fernanda.nbaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.fernanda.nbaapp.data.ApiService
import com.fernanda.nbaapp.data.MetaData
import com.fernanda.nbaapp.data.RetrofitInstance
import com.fernanda.nbaapp.data.Team
import com.fernanda.nbaapp.data.TeamsResponse
import com.fernanda.nbaapp.viewmodel.HomeUiState
import com.fernanda.nbaapp.viewmodel.HomeViewModel
import com.fernanda.nbaapp.viewmodel.SortType
import io.mockk.coEvery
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
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule(testDispatcher)

    private lateinit var mockApiService: ApiService
    private lateinit var viewModel: HomeViewModel

    private val mockTeams = listOf(
        Team(1, "Lakers", "LAL", "Los Angeles", "West"),
        Team(2, "Celtics", "BOS", "Boston", "East"),
        Team(3, "Bulls", "CHI", "Chicago", "East")
    )
    private val mockMeta = MetaData(nextPage = null)
    private val mockResponse = TeamsResponse(data = mockTeams, meta = mockMeta)

    @Before
    fun setUp() {
        mockApiService = mockk()
        mockkObject(RetrofitInstance)
        coEvery { RetrofitInstance.api } returns mockApiService
        coEvery { mockApiService.getAllTeams() } returns mockResponse
    }

    @Test
    fun `init - ao iniciar, carrega times com sucesso e define estado para Success`() = runTest {
        viewModel = HomeViewModel()

        assertTrue(viewModel.uiState.value is HomeUiState.Loading)
        testDispatcher.scheduler.advanceUntilIdle()


        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success)
        val successState = state as HomeUiState.Success
        assertEquals(3, successState.teams.size)
        assertEquals("Bulls", successState.teams[0].fullName)
        assertEquals("Celtics", successState.teams[1].fullName)
        assertEquals("Lakers", successState.teams[2].fullName)
    }

    @Test
    fun `init - ao iniciar, falha com HttpException 429 e define estado para Error`() = runTest {
        val httpException = HttpException(Response.error<Any>(429, mockk(relaxed = true)))
        coEvery { mockApiService.getAllTeams() } throws httpException
        viewModel = HomeViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Error)
        assertEquals(
            "Muitas requisições. Por favor, aguarde um minuto.",
            (state as HomeUiState.Error).message
        )
    }

    @Test
    fun `init - ao iniciar, falha com exceção genérica e define estado para Error`() = runTest {
        val exception = RuntimeException("Erro de rede")
        coEvery { mockApiService.getAllTeams() } throws exception

        viewModel = HomeViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Error)
        assertEquals(
            "Falha ao buscar times: ${exception.message}",
            (state as HomeUiState.Error).message
        )
    }

    @Test
    fun `sortTeams - reordena a lista com sucesso`() = runTest {
        viewModel = HomeViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Success)
        assertEquals(SortType.BY_NAME, viewModel.sortType.value)
        assertEquals("Bulls", (viewModel.uiState.value as HomeUiState.Success).teams[0].fullName)
        viewModel.sortTeams(SortType.BY_CITY)

        val stateByCity = viewModel.uiState.value as HomeUiState.Success
        assertEquals(SortType.BY_CITY, viewModel.sortType.value)
        assertEquals("Boston", stateByCity.teams[0].city)
        assertEquals("Chicago", stateByCity.teams[1].city)
        assertEquals("Los Angeles", stateByCity.teams[2].city)
        viewModel.sortTeams(SortType.BY_CONFERENCE)

        val stateByConf = viewModel.uiState.value as HomeUiState.Success
        assertEquals(SortType.BY_CONFERENCE, viewModel.sortType.value)
        assertEquals("East", stateByConf.teams[0].conference)
        assertEquals("East", stateByConf.teams[1].conference)
        assertEquals("West", stateByConf.teams[2].conference)
    }
}