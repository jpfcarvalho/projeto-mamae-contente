package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;

import java.math.BigDecimal;
import java.util.List;

public interface VendaService {

    VendaDTO realizarVenda(Long eventoId, VendaDTO vendaDTO);

    VendaDTO realizarVendaAvulsa(VendaDTO vendaDTO);

    VendaDTO atualizarStatusPagamento(Long vendaId, StatusPagamento status, FormaPagamento formaPagamento, BigDecimal valorPago);

    List<VendaDTO> listarVendasPorEvento(Long eventoId);

    List<VendaDTO> listarVendasBazar();

    List<VendaDTO> listarVendasAvulsas();

    VendaDTO buscarPorId(Long vendaId);

    void deletarVenda(Long vendaId);
}
