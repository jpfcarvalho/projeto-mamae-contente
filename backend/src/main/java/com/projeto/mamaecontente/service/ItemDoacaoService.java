package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemDoacaoDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.ItemDoacao;
import com.projeto.mamaecontente.model.enums.Tamanho;
import com.projeto.mamaecontente.repository.ItemDoacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemDoacaoService {

    private final ItemDoacaoRepository repository;
    private final ItemDoacaoMapper mapper;

    @Transactional
    public ItemDoacaoDTO salvar(ItemDoacaoDTO dto) {
        validarRegrasNegocio(dto);
        ItemDoacao entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDTO(entity);
    }

    @Transactional(readOnly = true)
    public List<ItemDoacaoDTO> listarTodos(String categoria, Tamanho tamanho) {
        List<ItemDoacao> itens;

        if (categoria != null && tamanho != null) {
            itens = repository.findByCategoriaAndTamanho(categoria, tamanho);
        } else if (categoria != null) {
            itens = repository.findByCategoria(categoria);
        } else if (tamanho != null) {
            itens = repository.findByTamanho(tamanho);
        } else {
            itens = repository.findAll();
        }

        return itens.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ItemDoacaoDTO buscarPorId(Long id) {
        ItemDoacao entity = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de doação não encontrado com o ID: " + id));
        return mapper.toDTO(entity);
    }

    @Transactional
    public ItemDoacaoDTO atualizar(Long id, ItemDoacaoDTO dto) {
        ItemDoacao entity = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de doação não encontrado com o ID: " + id));

        validarRegrasNegocio(dto);

        entity.setNome(dto.nome());
        entity.setCategoria(dto.categoria());
        entity.setTamanho(dto.tamanho());
        entity.setGenero(dto.genero());
        entity.setQuantidadeEstoque(dto.quantidadeEstoque());
        entity.setUrlImagem(dto.urlImagem());

        entity = repository.save(entity);
        return mapper.toDTO(entity);
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Item de doação não encontrado com o ID: " + id);
        }
        repository.deleteById(id);
    }

    private void validarRegrasNegocio(ItemDoacaoDTO dto) {
        if ("Roupa".equalsIgnoreCase(dto.categoria()) || "Roupas".equalsIgnoreCase(dto.categoria())) {
            if (dto.tamanho() == null) {
                throw new IllegalArgumentException("O campo Tamanho é obrigatório para a categoria Roupa.");
            }
        }
    }
}
