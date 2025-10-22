package com.fernanda.nbaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.fernanda.nbaapp.data.ApiService
import com.fernanda.nbaapp.data.MetaData
import com.fernanda.nbaapp.data.Player
import com.fernanda.nbaapp.data.PlayerTeam
import com.fernanda.nbaapp.data.PlayersResponse
import com.fernanda.nbaapp.data.RetrofitInstance
import com.fernanda.nbaapp.viewmodel.PlayersViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@ExperimentalCoroutinesApi
class PlayersViewModelTest {

    // Precisamos de um dispatcher que possamos controlar o tempo manualmente
    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule(testDispatcher)

    private lateinit var mockApiService: ApiService
    private lateinit var viewModel: PlayersViewModel

    // Dados de teste
    private val mockPlayer = Player(1, "Michael", "Jordan", PlayerTeam(3, "Bulls"))
    private val mockResponse = PlayersResponse(listOf(mockPlayer), MetaData(null))

    @Before
    fun setUp() {
        mockApiService = mockk()
        mockkObject(RetrofitInstance)
        coEvery { RetrofitInstance.api } returns mockApiService

        // Simulação padrão
        coEvery { mockApiService.searchPlayers(any()) } returns mockResponse

        viewModel = PlayersViewModel()
    }

    @Test
    fun `onSearchQueryChange - busca com sucesso após o debounce de 1200ms`() = runTest {
        val query = "Jordan"

        // Ação
        viewModel.onSearchQueryChange(query)

        // Verificação 1: O estado da query muda imediatamente
        assertEquals(query, viewModel.uiState.searchQuery)
        // Verificação 2: A API ainda não foi chamada
        coVerify(exactly = 0) { mockApiService.searchPlayers(any()) }
        // Verificação 3: O estado de 'players' ainda está vazio
        assertTrue(viewModel.uiState.players.isEmpty())

        // --- MUDANÇA AQUI ---
        // Ação 2: Avança o tempo e executa todas as tarefas pendentes
        testDispatcher.scheduler.advanceUntilIdle()

        // Verificação 4: A API foi chamada com a query correta
        coVerify(exactly = 1) { mockApiService.searchPlayers(query) }
        // Verificação 5: O estado foi atualizado com os jogadores
        assertEquals(1, viewModel.uiState.players.size)
        assertEquals("Michael", viewModel.uiState.players[0].firstName)
        assertFalse(viewModel.uiState.isLoading)
    }

    @Test
    fun `onSearchQueryChange - busca falha com erro 429`() = runTest {
        val query = "Error"
        // Preparação: Simula erro 429
        val httpException = HttpException(Response.error<Any>(429, mockk(relaxed = true)))
        coEvery { mockApiService.searchPlayers(query) } throws httpException

        // Ação
        viewModel.onSearchQueryChange(query)

        // --- MUDANÇA AQUI ---
        // Avança o tempo e executa todas as tarefas pendentes
        testDispatcher.scheduler.advanceUntilIdle()

        // Verificação
        coVerify(exactly = 1) { mockApiService.searchPlayers(query) }
        assertTrue(viewModel.uiState.players.isEmpty())
        assertFalse(viewModel.uiState.isLoading)
        assertEquals(
            "Muitas requisições. Por favor, aguarde um minuto.",
            viewModel.uiState.error
        )
    }

    @Test
    fun `onSearchQueryChange - query curta (menos de 2 chars) não dispara busca`() = runTest {
        val query = "J"

        // Ação
        viewModel.onSearchQueryChange(query)

        // --- MUDANÇA AQUI ---
        // Avança o tempo e executa todas as tarefas pendentes
        testDispatcher.scheduler.advanceUntilIdle()

        // Verificação
        // A API NÃO deve ser chamada
        coVerify(exactly = 0) { mockApiService.searchPlayers(any()) }
        assertTrue(viewModel.uiState.players.isEmpty())
        assertFalse(viewModel.uiState.isLoading)
    }

    @Test
    fun `onSearchQueryChange - debounce funciona e apenas a última query é chamada`() = runTest {
        // Ação 1
        viewModel.onSearchQueryChange("Jor")
        advanceTimeBy(500L) // Menos que 1200

        // Ação 2
        viewModel.onSearchQueryChange("Jord")
        advanceTimeBy(500L) // Total 1000

        // Ação 3
        viewModel.onSearchQueryChange("Jordan")

        // --- MUDANÇA AQUI ---
        // Avança o tempo e executa a ÚLTIMA tarefa pendente ("Jordan")
        testDispatcher.scheduler.advanceUntilIdle()

        // Verificação
        coVerify(exactly = 0) { mockApiService.searchPlayers("Jor") }
        coVerify(exactly = 0) { mockApiService.searchPlayers("Jord") }
        coVerify(exactly = 1) { mockApiService.searchPlayers("Jordan") }
        assertEquals(1, viewModel.uiState.players.size)
    }
}