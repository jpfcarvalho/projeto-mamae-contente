package com.projeto.mamaecontente.service;

import com.projeto.mamaecontente.dto.ItemVendaRequestDTO;
import com.projeto.mamaecontente.dto.VendaDTO;
import com.projeto.mamaecontente.model.Venda;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VendaMapper {

    public VendaDTO toDTO(Venda entity) {
        List<ItemVendaRequestDTO> itensDTO = entity.getItens().stream()
                .map(i -> new ItemVendaRequestDTO(i.getArtesanato().getId(), i.getArtesanato().getNome(), i.getQuantidadeVendida(), i.getPrecoPraticado()))
                .collect(Collectors.toList());

        Long eventoId = entity.getEvento() != null ? entity.getEvento().getId() : null;
        String eventoNome = entity.getEvento() != null ? entity.getEvento().getNome() : null;

        return new VendaDTO(
                entity.getId(),
                entity.getDataHora(),
                entity.getValorTotal(),
                entity.getValorPago(),
                entity.getFormaPagamento(),
                entity.getNomeCliente(),
                entity.getStatusPagamento(),
                eventoId,
                eventoNome,
                itensDTO,
                entity.getClientRequestId(),
                entity.getDataVendaCliente()
        );
    }
}
