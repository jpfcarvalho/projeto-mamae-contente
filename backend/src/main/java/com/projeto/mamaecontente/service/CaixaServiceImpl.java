package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.CaixaConsolidadoDTO;
import com.projeto.mamaecontente.dto.ExtratoDTO;
import com.projeto.mamaecontente.dto.FiadoDTO;
import com.projeto.mamaecontente.model.DoacaoFinanceira;
import com.projeto.mamaecontente.model.Venda;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import com.projeto.mamaecontente.repository.DoacaoFinanceiraRepository;
import com.projeto.mamaecontente.repository.VendaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CaixaServiceImpl implements CaixaService {

    private final VendaRepository vendaRepository;
    private final DoacaoFinanceiraRepository doacaoRepository;

    @Override
    @Transactional(readOnly = true)
    public CaixaConsolidadoDTO consolidado() {
        List<Venda> todasVendas = vendaRepository.findAll();
        List<DoacaoFinanceira> todasDoacoes = doacaoRepository.findAll();

        BigDecimal totalVendas = todasVendas.stream()
                .filter(v -> v.getStatusPagamento() == StatusPagamento.PAGO)
                .map(v -> v.getValorPago() != null ? v.getValorPago() : v.getValorTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBazar = todasVendas.stream()
                .filter(v -> v.getEvento() != null && v.getStatusPagamento() == StatusPagamento.PAGO)
                .map(v -> v.getValorPago() != null ? v.getValorPago() : v.getValorTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalVendaAvulsa = todasVendas.stream()
                .filter(v -> v.getEvento() == null && v.getStatusPagamento() == StatusPagamento.PAGO)
                .map(v -> v.getValorPago() != null ? v.getValorPago() : v.getValorTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDoacao = todasDoacoes.stream()
                .map(DoacaoFinanceira::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPix = somarPorFormaPagamento(todasVendas, FormaPagamento.PIX);
        BigDecimal totalDinheiro = somarPorFormaPagamento(todasVendas, FormaPagamento.DINHEIRO);
        BigDecimal totalDebito = somarPorFormaPagamento(todasVendas, FormaPagamento.DEBITO);
        BigDecimal totalCredito = somarPorFormaPagamento(todasVendas, FormaPagamento.CREDITO);

        List<Venda> fiados = todasVendas.stream()
                .filter(v -> v.getStatusPagamento() == StatusPagamento.PENDENTE)
                .sorted(Comparator.comparing(Venda::getDataHora).reversed())
                .toList();
        BigDecimal totalFiado = fiados.stream()
                .map(Venda::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Long quantidadeFiados = (long) fiados.size();

        BigDecimal totalGeral = totalVendas.add(totalDoacao);

        return new CaixaConsolidadoDTO(
                totalGeral, totalBazar, totalVendaAvulsa, totalDoacao,
                totalPix, totalDinheiro, totalDebito, totalCredito,
                totalFiado, quantidadeFiados
        );
    }

    private BigDecimal somarPorFormaPagamento(List<Venda> vendas, FormaPagamento forma) {
        return vendas.stream()
                .filter(v -> v.getStatusPagamento() == StatusPagamento.PAGO)
                .filter(v -> v.getFormaPagamento() == forma)
                .map(v -> v.getValorPago() != null ? v.getValorPago() : v.getValorTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FiadoDTO> fiados() {
        return vendaRepository.findByStatusPagamentoOrderByDataHoraDesc(StatusPagamento.PENDENTE)
                .stream()
                .map(v -> new FiadoDTO(
                        v.getId(),
                        v.getNomeCliente(),
                        v.getValorTotal(),
                        v.getDataHora(),
                        v.getEvento() != null ? v.getEvento().getNome() : null
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtratoDTO> extrato() {
        List<ExtratoDTO> extratos = new ArrayList<>();

        for (Venda v : vendaRepository.findAllByOrderByDataHoraDesc()) {
            String tipo = v.getEvento() != null ? "VENDA_BAZAR" : "VENDA_AVULSA";
            String descricao = "Venda " + (v.getNomeCliente() != null ? v.getNomeCliente() : "avulsa")
                    + (v.getEvento() != null ? " - " + v.getEvento().getNome() : "");
            extratos.add(new ExtratoDTO(
                    v.getDataHora(), tipo, descricao,
                    v.getValorPago() != null ? v.getValorPago() : v.getValorTotal(),
                    v.getFormaPagamento().name(),
                    v.getStatusPagamento().name()
            ));
        }

        for (DoacaoFinanceira d : doacaoRepository.findAllByOrderByDataHoraDesc()) {
            String descricao = "Doação" + (d.getNomeDoador() != null ? " - " + d.getNomeDoador() : "")
                    + (d.getEvento() != null ? " (" + d.getEvento().getNome() + ")" : "");
            extratos.add(new ExtratoDTO(
                    d.getDataHora(), "DOACAO", descricao,
                    d.getValor(), d.getFormaPagamento().name(), "PAGO"
            ));
        }

        extratos.sort(Comparator.comparing(ExtratoDTO::data).reversed());

        return extratos;
    }
}
