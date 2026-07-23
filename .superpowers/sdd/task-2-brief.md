# Task 2: Backend — Add listarVendasBazar/Avulsas to VendaService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java`

**Steps:**
1. Add `List<VendaDTO> listarVendasBazar()` and `List<VendaDTO> listarVendasAvulsas()` to VendaService interface
2. Implement in VendaServiceImpl using:
   - `vendaRepository.findByEventoIdIsNotNull()` + `vendaMapper::toDTO`
   - `vendaRepository.findByEventoIdIsNull()` + `vendaMapper::toDTO`
3. Run `mvn compile -q` to verify
4. Commit

**Existing VendaService.java:**
```java
public interface VendaService {
    VendaDTO realizarVenda(Long eventoId, VendaDTO vendaDTO);
    VendaDTO realizarVendaAvulsa(VendaDTO vendaDTO);
    VendaDTO atualizarStatusPagamento(Long vendaId, StatusPagamento status, FormaPagamento formaPagamento, BigDecimal valorPago);
    List<VendaDTO> listarVendasPorEvento(Long eventoId);
    VendaDTO buscarPorId(Long vendaId);
}
```

**VendaRepository already has:**
- `List<Venda> findByEventoIdIsNull();`
- `List<Venda> findByEventoIdIsNotNull();`
