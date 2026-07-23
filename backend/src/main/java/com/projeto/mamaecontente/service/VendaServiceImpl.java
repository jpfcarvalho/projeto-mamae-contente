package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.exception.RecursoNaoEncontradoException;
import com.projeto.mamaecontente.exception.RegraNegocioException;
import com.projeto.mamaecontente.model.*;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.repository.ArtesanatoRepository;
import com.projeto.mamaecontente.repository.EventoBazarRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class VendaServiceImpl implements VendaService {

    private final VendaRepository vendaRepository;
    private final EventoBazarRepository eventoRepository;
    private final ArtesanatoRepository artesanatoRepository;
    private final VendaMapper vendaMapper;

    @Override
    @Transactional
    public VendaDTO realizarVenda(Long eventoId, VendaDTO vendaDTO) {
        EventoBazar evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com ID: " + eventoId));

        if (evento.getStatus() != com.projeto.mamaecontente.model.enums.StatusEventoBazar.OCORRENDO) {
            throw new RegraNegocioException("Não é possível realizar vendas em um evento que não está OCORRENDO.");
        }

        Venda venda = Venda.builder()
                .evento(evento)
                .formaPagamento(vendaDTO.formaPagamento())
                .nomeCliente(vendaDTO.nomeCliente())
                .statusPagamento(vendaDTO.statusPagamento() != null ? vendaDTO.statusPagamento() : StatusPagamento.PAGO)
                .valorTotal(BigDecimal.ZERO)
                .itens(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemVendaRequestDTO itemDTO : vendaDTO.itens()) {
            Artesanato artesanato = artesanatoRepository.findById(itemDTO.artesanatoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + itemDTO.artesanatoId()));

            artesanato.baixarEstoque(itemDTO.quantidade());
            artesanatoRepository.save(artesanato);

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
        Venda salva = vendaRepository.save(venda);

        return vendaMapper.toDTO(salva);
    }

    @Override
    @Transactional
    public VendaDTO realizarVendaAvulsa(VendaDTO vendaDTO) {
        Venda venda = Venda.builder()
                .formaPagamento(vendaDTO.formaPagamento())
                .nomeCliente(vendaDTO.nomeCliente())
                .statusPagamento(vendaDTO.statusPagamento() != null ? vendaDTO.statusPagamento() : StatusPagamento.PAGO)
                .valorTotal(BigDecimal.ZERO)
                .itens(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemVendaRequestDTO itemDTO : vendaDTO.itens()) {
            Artesanato artesanato = artesanatoRepository.findById(itemDTO.artesanatoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado com ID: " + itemDTO.artesanatoId()));

            artesanato.baixarEstoque(itemDTO.quantidade());
            artesanatoRepository.save(artesanato);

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
        Venda salva = vendaRepository.save(venda);

        return vendaMapper.toDTO(salva);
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
        if (!vendaRepository.existsById(vendaId)) {
            throw new RecursoNaoEncontradoException("Venda não encontrada com ID: " + vendaId);
        }
        vendaRepository.deleteById(vendaId);
    }
}
