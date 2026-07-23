# Task 3: Backend — Add deletarVenda to VendaService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/VendaServiceImpl.java`

**Steps:**
1. Add `void deletarVenda(Long vendaId)` to VendaService interface
2. Implement in VendaServiceImpl: check `vendaRepository.existsById(vendaId)`, throw `RecursoNaoEncontradoException` if not found, then `vendaRepository.deleteById(vendaId)`
3. Run `mvn compile -q` to verify
4. Commit

**RecursoNaoEncontradoException is already imported** in VendaServiceImpl (used in `atualizarStatusPagamento`).
