package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.Genero;
import com.projeto.mamaecontente.model.enums.Tamanho;
import com.projeto.mamaecontente.repository.ItemDoacaoRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ItemDoacaoServiceTest {

    @Mock
    private ItemDoacaoRepository repository;

    @Mock
    private ItemDoacaoMapper mapper;

    private ItemDoacaoServiceImpl service;

    private ItemDoacaoDTO dto;
    private ItemDoacao entity;

    @BeforeEach
    void setUp() {
        service = new ItemDoacaoServiceImpl(repository, mapper);
        dto = new ItemDoacaoDTO(1L, "Body RN", "Roupas",
                Tamanho.RN, Genero.U, 10, "url_imagem");

                entity = ItemDoacao.builder()
                .id(1L)
                .nome("Body RN")
                .categoria("Roupas")
                .tamanho(Tamanho.RN)
                .genero(Genero.U)
                .quantidadeEstoque(10)
                .urlImagem("url_imagem")
                .build();

    }

    @Test
    void shouldReturnItemDoacaoDTOWhenSalvarIsCalled() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(any(ItemDoacao.class))).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        ItemDoacaoDTO saved = service.salvar(dto);

        assertEquals(dto, saved);
    }

    @Test
    void shouldThrowExceptionWhenSalvarRoupaWithoutTamanho() {
        ItemDoacaoDTO dtoSemTamanho = new ItemDoacaoDTO(1L, "Body RN", "Roupas",
                null, Genero.U, 10, "url_foto");

        Assertions.assertThatThrownBy(() -> service.salvar(dtoSemTamanho))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("O campo Tamanho é obrigatório para a categoria Roupa.");
    }

    @Test
    void shouldReturnListOfItemDoacaoDTOWhenListarTodosIsCalled() {
        Page<ItemDoacao> page = new PageImpl<>(java.util.List.of(entity));
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);

        Page<ItemDoacaoDTO> result = service.listarTodos(null, null, Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void shouldReturnItemDoacaoDTOWhenBuscarPorIdExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);

        ItemDoacaoDTO result = service.buscarPorId(1L);

        assertEquals(dto, result);
    }

    @Test
    void shouldThrowExceptionWhenBuscarPorIdDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> service.buscarPorId(1L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Item de doação não encontrado");
    }

    @Test
    void shouldReturnUpdatedItemDoacaoDTOWhenAtualizarIsCalled() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(ItemDoacao.class))).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        ItemDoacaoDTO result = service.atualizar(1L, dto);

        assertEquals(dto, result);
    }

    @Test
    void shouldThrowExceptionWhenAtualizarDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> service.atualizar(1L, dto))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Item de doação não encontrado");
    }

    @Test
    void shouldDeleteWhenItemExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deletar(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletarDoesNotExist() {
        when(repository.existsById(1L)).thenReturn(false);

        Assertions.assertThatThrownBy(() -> service.deletar(1L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Item de doação não encontrado");
    }
}
