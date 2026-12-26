package com.projeto.mamaecontente.dto;

import com.projeto.mamaecontente.model.enums.FormaPagamento;
import com.projeto.mamaecontente.model.enums.StatusPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
    List<@NotNull(message = "Item da venda não pode ser nulo") @Valid ItemVendaRequestDTO> itens,
    @Size(max = 36, message = "O identificador da requisição deve ter no máximo 36 caracteres")
    String clientRequestId,
    LocalDateTime dataVendaCliente
) {
    public VendaDTO(
        Long id,
        LocalDateTime dataHora,
        BigDecimal valorTotal,
        BigDecimal valorPago,
        FormaPagamento formaPagamento,
        String nomeCliente,
        StatusPagamento statusPagamento,
        Long eventoId,
        String eventoNome,
        List<ItemVendaRequestDTO> itens
    ) {
        this(id, dataHora, valorTotal, valorPago, formaPagamento, nomeCliente, statusPagamento, eventoId, eventoNome, itens, null, null);
    }
}
