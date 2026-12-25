package com.projeto.mamaecontente.ui.viewmodel

import com.projeto.mamaecontente.data.repository.BazarRepository
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BazarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `getEventos sucesso emite Success com lista de eventos`() = runTest(testDispatcher) {
        val eventos = listOf(
            EventoBazar(1L, "Bazar de Natal", "2026-12-01T09:00:00", null, "Sede", StatusEventoBazar.AGENDADO),
            EventoBazar(2L, "Feira Solidária", "2026-12-10T10:00:00", null, "Praça", StatusEventoBazar.OCORRENDO)
        )
        val viewModel = BazarViewModel(FakeBazarRepository(eventosResult = Result.success(eventos)))

        viewModel.getEventos()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is BazarUiState.Success)
        assertEquals(2, (state as BazarUiState.Success).eventos.size)
        assertEquals("Bazar de Natal", state.eventos[0].nome)
    }

    @Test
    fun `getEventos falha emite Error com mensagem`() = runTest(testDispatcher) {
        val viewModel = BazarViewModel(
            FakeBazarRepository(eventosResult = Result.failure(RuntimeException("Sem conexão")))
        )

        viewModel.getEventos()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is BazarUiState.Error)
        assertEquals("Sem conexão", (state as BazarUiState.Error).message)
    }

    @Test
    fun `updateStatus sucesso recarrega lista de eventos`() = runTest(testDispatcher) {
        val repo = FakeBazarRepository(
            eventosResult = Result.success(
                listOf(EventoBazar(1L, "Bazar", "2026-12-01T09:00:00", null, "Sede", StatusEventoBazar.OCORRENDO))
            )
        )
        val viewModel = BazarViewModel(repo)

        viewModel.updateStatus(1L, StatusEventoBazar.OCORRENDO)
        advanceUntilIdle()

        assertEquals(StatusEventoBazar.OCORRENDO, repo.lastUpdatedStatus)
        assertTrue(viewModel.uiState.value is BazarUiState.Success)
    }

    private class FakeBazarRepository(
        private val eventosResult: Result<List<EventoBazar>> = Result.success(emptyList())
    ) : BazarRepository {
        var lastUpdatedStatus: StatusEventoBazar? = null

        override suspend fun getEventos(): Result<List<EventoBazar>> = eventosResult
        override suspend fun getEventoById(id: Long): Result<EventoBazar> =
            Result.failure(UnsupportedOperationException())
        override suspend fun createEvento(evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateEvento(id: Long, evento: EventoBazar): Result<EventoBazar> = Result.success(evento)
        override suspend fun updateStatusEvento(id: Long, status: StatusEventoBazar): Result<EventoBazar> {
            lastUpdatedStatus = status
            return Result.success(EventoBazar(id, "Bazar", "2026-12-01T09:00:00", null, "Sede", status))
        }
        override suspend fun getVendasEvento(eventoId: Long): Result<List<Venda>> = Result.success(emptyList())
        override suspend fun realizarVenda(eventoId: Long, venda: Venda): Result<Venda> = Result.success(venda)
        override suspend fun realizarVendaAvulsa(venda: Venda): Result<Venda> = Result.success(venda)
        override suspend fun updateStatusPagamento(
            eventoId: Long,
            vendaId: Long,
            status: StatusPagamento,
            formaPagamento: FormaPagamento?
        ): Result<Venda> = Result.failure(UnsupportedOperationException())
    }
}
