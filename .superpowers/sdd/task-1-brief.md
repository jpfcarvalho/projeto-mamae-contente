# Task 1: Backend — Add eventoId/eventoNome to VendaDTO and VendaMapper

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/dto/VendaDTO.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaMapper.java`

**Steps:**
1. Add `Long eventoId` and `String eventoNome` fields to the VendaDTO record
2. Update VendaMapper.toDTO() to populate these new fields from `entity.getEvento().getId()` and `entity.getEvento().getNome()` (null-safe)
3. Run `mvn compile -q` to verify
4. Commit

**Existing VendaDTO.java structure:**
```java
public record VendaDTO(
    Long id,
    LocalDateTime dataHora,
    BigDecimal valorTotal,
    BigDecimal valorPago,
    @NotNull(message = "A forma de pagamento é obrigatória")
    FormaPagamento formaPagamento,
    String nomeCliente,
    StatusPagamento statusPagamento,
    @NotEmpty(message = "A venda deve conter pelo menos um item")
    List<ItemVendaRequestDTO> itens
) {
}
```

**Existing VendaMapper.toDTO():**
```java
public VendaDTO toDTO(Venda entity) {
    List<ItemVendaRequestDTO> itensDTO = entity.getItens().stream()
            .map(i -> new ItemVendaRequestDTO(i.getArtesanato().getId(), i.getArtesanato().getNome(), i.getQuantidadeVendida(), i.getPrecoPraticado()))
            .collect(Collectors.toList());

    return new VendaDTO(
            entity.getId(),
            entity.getDataHora(),
            entity.getValorTotal(),
            entity.getValorPago(),
            entity.getFormaPagamento(),
            entity.getNomeCliente(),
            entity.getStatusPagamento(),
            itensDTO
    );
}
```

**Venda entity has:** `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "evento_id") private EventoBazar evento;`
**EventoBazar has:** `private String nome;`, `private Long id;`
