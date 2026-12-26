package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.exception.ConflitoNegocioException;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusEventoBazar;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class VendaServiceImpl implements VendaService {

    private final VendaRepository vendaRepository;
    private final EventoBazarRepository eventoRepository;
    private final ArtesanatoRepository artesanatoRepository;
    private final VendaMapper vendaMapper;
    private final TransactionOperations transactionOperations;

    @Override
    public VendaDTO realizarVenda(Long eventoId, VendaDTO vendaDTO) {
        return executarCriacaoIdempotente(eventoId, vendaDTO);
    }

    @Override
    public VendaDTO realizarVendaAvulsa(VendaDTO vendaDTO) {
        return executarCriacaoIdempotente(null, vendaDTO);
    }

    private VendaDTO executarCriacaoIdempotente(Long eventoId, VendaDTO vendaDTO) {
        String normalizedRequestId = normalizeRequestId(vendaDTO.clientRequestId());
        if (normalizedRequestId != null) {
            Optional<VendaDTO> existente = buscarVendaIdempotente(normalizedRequestId, eventoId);
            if (existente.isPresent()) {
                return existente.get();
            }
        }

        try {
            return transactionOperations.execute(status -> persistirNovaVenda(eventoId, vendaDTO, normalizedRequestId));
        } catch (DataIntegrityViolationException ex) {
            if (normalizedRequestId != null) {
                Optional<VendaDTO> existente = buscarVendaIdempotente(normalizedRequestId, eventoId);
                if (existente.isPresent()) {
                    return existente.get();
                }
            }
            throw ex;
        }
    }

    private Optional<VendaDTO> buscarVendaIdempotente(String normalizedRequestId, Long eventoIdEsperado) {
        return transactionOperations.execute(status -> vendaRepository.findByClientRequestId(normalizedRequestId)
                .map(existente -> {
                    Long eventoIdExistente = existente.getEvento() != null ? existente.getEvento().getId() : null;
                    if (!Objects.equals(eventoIdExistente, eventoIdEsperado)) {
                        throw new ConflitoNegocioException(
                                "Identificador da requisição (clientRequestId) já utilizado em outra venda."
                        );
                    }
                    return vendaMapper.toDTO(existente);
                }));
    }

    private VendaDTO persistirNovaVenda(Long eventoId, VendaDTO vendaDTO, String normalizedRequestId) {
        EventoBazar evento = null;
        if (eventoId != null) {
            evento = eventoRepository.findById(eventoId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + eventoId));
            validarStatusEventoParaVenda(evento, vendaDTO);
        }

        Venda venda = Venda.builder()
                .evento(evento)
                .formaPagamento(vendaDTO.formaPagamento())
                .nomeCliente(vendaDTO.nomeCliente())
                .statusPagamento(vendaDTO.statusPagamento() != null ? vendaDTO.statusPagamento() : StatusPagamento.PAGO)
                .valorTotal(BigDecimal.ZERO)
                .clientRequestId(normalizedRequestId)
                .dataVendaCliente(vendaDTO.dataVendaCliente())
                .itens(new ArrayList<>())
                .build();

        processarItens(venda, vendaDTO.itens());
        Venda salva = vendaRepository.saveAndFlush(venda);
        return vendaMapper.toDTO(salva);
    }

    private void validarStatusEventoParaVenda(EventoBazar evento, VendaDTO vendaDTO) {
        if (evento.getStatus() == StatusEventoBazar.OCORRENDO) {
            return;
        }
        if (evento.getStatus() == StatusEventoBazar.FINALIZADO) {
            boolean realizadaAntesDoFechamento = vendaDTO.dataVendaCliente() != null
                    && evento.getDataFim() != null
                    && !vendaDTO.dataVendaCliente().isAfter(evento.getDataFim());
            if (realizadaAntesDoFechamento) {
                return;
            }
            throw new ConflitoNegocioException(
                    "Evento já finalizado: venda offline posterior ao encerramento ou sem data de registro."
            );
        }
        throw new RegraNegocioException("Não é possível realizar vendas em um evento que não está OCORRENDO.");
    }

    private String normalizeRequestId(String clientRequestId) {
        if (clientRequestId == null) {
            return null;
        }
        String trimmed = clientRequestId.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void processarItens(Venda venda, List<ItemVendaRequestDTO> itens) {
        // Agrega quantidades por artesanatoId em ordem crescente (anti-deadlock + sem locks duplicados)
        Map<Long, Integer> quantidadePorArtesanato = new TreeMap<>();
        for (ItemVendaRequestDTO itemDTO : itens) {
            if (itemDTO.quantidade() == null || itemDTO.quantidade() <= 0) {
                throw new RegraNegocioException("A quantidade para baixar deve ser maior que zero.");
            }
            quantidadePorArtesanato.merge(itemDTO.artesanatoId(), itemDTO.quantidade(), Integer::sum);
        }

        Map<Long, Artesanato> artesanatosTravados = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : quantidadePorArtesanato.entrySet()) {
            Long artesanatoId = entry.getKey();
            int totalSolicitado = entry.getValue();

            Artesanato artesanato = artesanatoRepository.findByIdForUpdate(artesanatoId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + artesanatoId));
            int disponivel = artesanato.getQuantidade() != null ? artesanato.getQuantidade() : 0;
            if (disponivel < totalSolicitado) {
                throw new ConflitoNegocioException(
                        "Estoque insuficiente para o item: " + artesanato.getNome()
                                + " (disponível: " + disponivel
                                + ", solicitado: " + totalSolicitado + ")"
                );
            }
            artesanato.setQuantidade(disponivel);
            artesanato.baixarEstoque(totalSolicitado);
            artesanatoRepository.save(artesanato);
            artesanatosTravados.put(artesanatoId, artesanato);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (ItemVendaRequestDTO itemDTO : itens) {
            Artesanato artesanato = artesanatosTravados.get(itemDTO.artesanatoId());
            ItemVenda itemVenda = ItemVenda.builder()
                    .venda(venda)
                    .artesanato(artesanato)
                    .quantidadeVendida(itemDTO.quantidade())
                    .precoPraticado(itemDTO.precoPraticado())
                    .build();
            venda.getItens().add(itemVenda);
            total = total.add(itemVenda.getPrecoPraticado().multiply(BigDecimal.valueOf(itemVenda.getQuantidadeVendida())));
        }
        venda.setValorTotal(total);
    }

    @Override
    @Transactional
    public VendaDTO atualizarStatusPagamento(Long vendaId, StatusPagamento status, FormaPagamento formaPagamento, BigDecimal valorPago) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada com ID: " + vendaId));
        venda.setStatusPagamento(status);
        if (formaPagamento != null) {
            venda.setFormaPagamento(formaPagamento);
        }
        if (valorPago != null) {
            venda.setValorPago(valorPago);
        } else {
            venda.setValorPago(venda.getValorTotal());
        }
        return vendaMapper.toDTO(vendaRepository.save(venda));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendaDTO> listarVendasPorEvento(Long eventoId) {
        return vendaRepository.findByEventoId(eventoId).stream()
                .map(vendaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendaDTO> listarVendasBazar() {
        return vendaRepository.findByEventoIdIsNotNull().stream()
                .map(vendaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendaDTO> listarVendasAvulsas() {
        return vendaRepository.findByEventoIdIsNull().stream()
                .map(vendaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VendaDTO buscarPorId(Long vendaId) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada com ID: " + vendaId));
        return vendaMapper.toDTO(venda);
    }

    @Override
    @Transactional
    public void deletarVenda(Long vendaId) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada com ID: " + vendaId));
        Map<Long, Integer> reposicaoPorArtesanato = new TreeMap<>();
        for (ItemVenda item : venda.getItens()) {
            if (item.getArtesanato() != null && item.getArtesanato().getId() != null) {
                reposicaoPorArtesanato.merge(item.getArtesanato().getId(), item.getQuantidadeVendida(), Integer::sum);
            }
        }
        for (Map.Entry<Long, Integer> entry : reposicaoPorArtesanato.entrySet()) {
            artesanatoRepository.findByIdForUpdate(entry.getKey()).ifPresent(artesanato -> {
                if (artesanato.getQuantidade() == null) {
                    artesanato.setQuantidade(0);
                }
                artesanato.reporEstoque(entry.getValue());
                artesanatoRepository.save(artesanato);
            });
        }
        vendaRepository.delete(venda);
    }
}
