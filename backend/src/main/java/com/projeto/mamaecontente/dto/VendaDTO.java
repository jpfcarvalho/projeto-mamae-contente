package com.projeto.mamaecontente.dto;

import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaDTO(
    Long id,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    BigDecimal valorPago,
    @NotNull(message = "A forma de pagamento é obrigatória")
    FormaPagamento formaPagamento,
    String nomeCliente,
    StatusPagamento statusPagamento,
    Long eventoId,
    String eventoNome,
    @NotEmpty(message = "A venda deve conter pelo menos um item")
    List<@NotNull(message = "Item da venda não pode ser nulo") @Valid ItemVendaRequestDTO> itens
) {
}
