package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ArtesanatoDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.Artesanato;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ArtesanatoServiceImpl implements ArtesanatoService {

    private final ArtesanatoRepository artesanatoRepository;

    private final ArtesanatoMapper artesanatoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ArtesanatoDTO> listar(Pageable pageable) {
        return artesanatoRepository.findAll(pageable)
                .map(artesanatoMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtesanatoDTO buscarPorId(Long id) {
        return artesanatoRepository.findById(id)
                .map(artesanatoMapper::toDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Artesanato não encontrado com ID: " + id));
    }

    @Override
    @Transactional
    public ArtesanatoDTO salvar(ArtesanatoDTO artesanatoDTO) {
        Artesanato artesanato = artesanatoMapper.toEntity(artesanatoDTO);
        Artesanato savedArtesanato = artesanatoRepository.save(artesanato);
        return artesanatoMapper.toDTO(savedArtesanato);
    }

    @Override
    @Transactional
    public ArtesanatoDTO atualizar(Long id, ArtesanatoDTO artesanatoDTO) {
        return artesanatoRepository.findById(id)
                .map(artesanato -> {
                    artesanato.setNome(artesanatoDTO.nome());
                    artesanato.setDescricao(artesanatoDTO.descricao());
                    artesanato.setPreco(artesanatoDTO.preco());
                    artesanato.setQuantidade(artesanatoDTO.quantidade());
                    artesanato.setUrlImagem(artesanatoDTO.urlImagem());
                    Artesanato updatedArtesanato = artesanatoRepository.save(artesanato);
                    return artesanatoMapper.toDTO(updatedArtesanato);
                })
                .orElseThrow(() -> new RecursoNaoEncontradoException("Artesanato não encontrado com ID: " + id));
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Artesanato artesanato = artesanatoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Artesanato não encontrado com ID: " + id));
        artesanatoRepository.delete(artesanato);
    }
}
