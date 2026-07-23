package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.DoacaoFinanceiraDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.EventoBazar;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DoacaoFinanceiraServiceImpl implements DoacaoFinanceiraService {

    private final DoacaoFinanceiraRepository repository;
    private final EventoBazarRepository eventoRepository;

    @Override
    @Transactional
    public DoacaoFinanceiraDTO criar(DoacaoFinanceiraDTO dto) {
        DoacaoFinanceira.DoacaoFinanceiraBuilder builder = DoacaoFinanceira.builder()
                .valor(dto.valor())
                .formaPagamento(dto.formaPagamento())
                .nomeDoador(dto.nomeDoador());

        if (dto.eventoId() != null) {
            EventoBazar evento = eventoRepository.findById(dto.eventoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + dto.eventoId()));
            builder.evento(evento);
        }

        DoacaoFinanceira entity = repository.save(builder.build());
        return toDTO(entity);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Doação financeira não encontrada com ID: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoacaoFinanceiraDTO> listarTodas() {
        return repository.findAllByOrderByDataHoraDesc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private DoacaoFinanceiraDTO toDTO(DoacaoFinanceira entity) {
        return new DoacaoFinanceiraDTO(
                entity.getId(),
                entity.getValor(),
                entity.getFormaPagamento(),
                entity.getDataHora(),
                entity.getNomeDoador(),
                entity.getEvento() != null ? entity.getEvento().getId() : null
        );
    }
}
