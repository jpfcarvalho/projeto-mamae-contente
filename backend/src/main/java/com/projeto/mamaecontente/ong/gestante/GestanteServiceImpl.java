package com.projeto.mamaecontente.ong.gestante;

import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GestanteServiceImpl implements GestanteService {

    private final GestanteRepository repository;

    @Override
    @Transactional
    public GestanteDTO salvar(GestanteDTO dto) {
        Gestante gestante = toEntity(dto);
        gestante.setDataCadastro(LocalDate.now());
        return toDTO(repository.save(gestante));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GestanteDTO> listarTodas(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public GestanteDTO buscarPorId(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gestante não encontrada com ID: " + id)));
    }

    @Override
    @Transactional
    public GestanteDTO atualizar(Long id, GestanteDTO dto) {
        Gestante gestante = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gestante não encontrada com ID: " + id));
        gestante.setNome(dto.nome());
        gestante.setEndereco(dto.endereco());
        gestante.setContato(dto.contato());
        gestante.setDataPrevistaParto(dto.dataPrevistaParto());
        gestante.setObservacoes(dto.observacoes());
        return toDTO(repository.save(gestante));
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Gestante não encontrada com ID: " + id);
        }
        repository.deleteById(id);
    }

    private Gestante toEntity(GestanteDTO dto) {
        return Gestante.builder()
                .nome(dto.nome())
                .endereco(dto.endereco())
                .contato(dto.contato())
                .dataPrevistaParto(dto.dataPrevistaParto())
                .observacoes(dto.observacoes())
                .build();
    }

    private GestanteDTO toDTO(Gestante gestante) {
        return new GestanteDTO(
                gestante.getId(),
                gestante.getNome(),
                gestante.getEndereco(),
                gestante.getContato(),
                gestante.getDataPrevistaParto(),
                gestante.getDataCadastro(),
                gestante.getObservacoes()
        );
    }
}
