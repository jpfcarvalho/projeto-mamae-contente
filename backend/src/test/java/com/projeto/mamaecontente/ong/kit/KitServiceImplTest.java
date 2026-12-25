package com.projeto.mamaecontente.ong.kit;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.StatusKit;
import com.projeto.mamaecontente.ong.gestante.Gestante;
import com.projeto.mamaecontente.ong.gestante.GestanteRepository;
import com.projeto.mamaecontente.repository.ItemDoacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KitServiceImplTest {

    @Mock
    private KitRepository kitRepository;

    @Mock
    private KitItemRepository kitItemRepository;

    @Mock
    private GestanteRepository gestanteRepository;

    @Mock
    private ItemDoacaoRepository itemDoacaoRepository;

    private KitServiceImpl service;

    private Gestante gestante;
    private Kit kit;
    private ItemDoacao itemDoacao;
    private KitItem kitItem;

    @BeforeEach
    void setUp() {
        service = new KitServiceImpl(kitRepository, kitItemRepository, gestanteRepository, itemDoacaoRepository);
        gestante = Gestante.builder()
                .id(1L)
                .nome("Maria")
                .dataPrevistaParto(LocalDate.of(2026, 12, 1))
                .build();
        kit = Kit.builder()
                .id(10L)
                .gestante(gestante)
                .status(StatusKit.MONTAGEM)
                .dataCriacao(LocalDateTime.now())
                .build();
        itemDoacao = ItemDoacao.builder()
                .id(100L)
                .nome("Fralda RN")
                .quantidadeEstoque(20)
                .build();
        kitItem = KitItem.builder()
                .id(1000L)
                .kit(kit)
                .itemDoacao(itemDoacao)
                .quantidade(5)
                .build();
    }

    @Test
    void criar_shouldReturnKitDTO() {
        when(gestanteRepository.findById(1L)).thenReturn(Optional.of(gestante));
        when(kitRepository.save(any(Kit.class))).thenReturn(kit);
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of());

        KitDTO dto = service.criar(1L);

        assertEquals(kit.getId(), dto.id());
        assertEquals(gestante.getId(), dto.gestanteId());
        assertEquals(StatusKit.MONTAGEM, dto.status());
    }

    @Test
    void criar_shouldThrowWhenGestanteNotFound() {
        when(gestanteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(99L));
    }

    @Test
    void adicionarItem_shouldReserveStock() {
        KitItemDTO dto = new KitItemDTO(null, null, 100L, null, 3);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(itemDoacaoRepository.findById(100L)).thenReturn(Optional.of(itemDoacao));
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of());

        KitDTO result = service.adicionarItem(10L, dto);

        assertEquals(17, itemDoacao.getQuantidadeEstoque());
        verify(itemDoacaoRepository).save(itemDoacao);
        verify(kitItemRepository).save(any(KitItem.class));
    }

    @Test
    void adicionarItem_shouldThrowWhenKitAlreadyDelivered() {
        kit.setStatus(StatusKit.ENTREGUE);
        KitItemDTO dto = new KitItemDTO(null, null, 100L, null, 3);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));

        assertThrows(RegraNegocioException.class, () -> service.adicionarItem(10L, dto));
    }

    @Test
    void adicionarItem_shouldThrowWhenInsufficientStock() {
        KitItemDTO dto = new KitItemDTO(null, null, 100L, null, 50);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(itemDoacaoRepository.findById(100L)).thenReturn(Optional.of(itemDoacao));

        assertThrows(RegraNegocioException.class, () -> service.adicionarItem(10L, dto));
    }

    @Test
    void removerItem_shouldRestoreStock() {
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findById(1000L)).thenReturn(Optional.of(kitItem));
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of());

        service.removerItem(10L, 1000L);

        assertEquals(25, itemDoacao.getQuantidadeEstoque());
        verify(itemDoacaoRepository).save(itemDoacao);
        verify(kitItemRepository).delete(kitItem);
    }

    @Test
    void removerItem_shouldThrowWhenKitAlreadyDelivered() {
        kit.setStatus(StatusKit.ENTREGUE);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));

        assertThrows(RegraNegocioException.class, () -> service.removerItem(10L, 1000L));
    }

    @Test
    void removerItem_shouldThrowWhenItemNotInKit() {
        Kit otherKit = Kit.builder().id(99L).build();
        KitItem otherKitItem = KitItem.builder().id(1000L).kit(otherKit).build();
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findById(1000L)).thenReturn(Optional.of(otherKitItem));

        assertThrows(RegraNegocioException.class, () -> service.removerItem(10L, 1000L));
    }

    @Test
    void entregar_shouldChangeStatusToDelivered() {
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitRepository.save(any(Kit.class))).thenReturn(kit);
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of(kitItem));

        KitDTO result = service.entregar(10L);

        assertEquals(StatusKit.ENTREGUE, result.status());
        assertNotNull(result.dataEntrega());
    }

    @Test
    void entregar_shouldThrowWhenKitEmpty() {
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of());

        assertThrows(RegraNegocioException.class, () -> service.entregar(10L));
    }

    @Test
    void entregar_shouldThrowWhenAlreadyDelivered() {
        kit.setStatus(StatusKit.ENTREGUE);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));

        assertThrows(RegraNegocioException.class, () -> service.entregar(10L));
    }

    @Test
    void buscarPorId_shouldReturnKitDTO() {
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of());

        KitDTO result = service.buscarPorId(10L);

        assertEquals(10L, result.id());
        assertEquals(gestante.getNome(), result.gestanteNome());
    }

    @Test
    void buscarPorId_shouldThrowWhenNotFound() {
        when(kitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listarTodos_shouldReturnPage() {
        when(kitRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(kit)));
        when(kitItemRepository.findAllByKitIdIn(any())).thenReturn(List.of());

        Page<KitDTO> result = service.listarTodos(PageRequest.of(0, 10));

        assertEquals(1, result.getContent().size());
        assertEquals(10L, result.getContent().getFirst().id());
    }

    @Test
    void deletar_shouldRestoreStockAndRemoveKitAndItems() {
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));
        when(kitItemRepository.findByKitId(10L)).thenReturn(List.of(kitItem));

        service.deletar(10L);

        assertEquals(25, itemDoacao.getQuantidadeEstoque());
        verify(itemDoacaoRepository).save(itemDoacao);
        verify(kitItemRepository).deleteByKitId(10L);
        verify(kitRepository).deleteById(10L);
    }

    @Test
    void deletar_whenDelivered_shouldNotRestoreStock() {
        kit.setStatus(StatusKit.ENTREGUE);
        when(kitRepository.findById(10L)).thenReturn(Optional.of(kit));

        service.deletar(10L);

        assertEquals(20, itemDoacao.getQuantidadeEstoque());
        verify(itemDoacaoRepository, never()).save(any());
        verify(kitItemRepository).deleteByKitId(10L);
        verify(kitRepository).deleteById(10L);
    }

    @Test
    void deletar_shouldThrowWhenNotFound() {
        when(kitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar(99L));
    }
}
