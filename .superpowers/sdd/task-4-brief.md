# Task 4: Backend — Add delete to DoacaoFinanceiraService

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraService.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/service/DoacaoFinanceiraServiceImpl.java`

**Steps:**
1. Add `void deletar(Long id)` to DoacaoFinanceiraService interface
2. Implement in DoacaoFinanceiraServiceImpl: check `repository.existsById(id)`, throw `RecursoNaoEncontradoException` if not found, then `repository.deleteById(id)`
3. Run `mvn compile -q` to verify
4. Commit

**Existing DoacaoFinanceiraService.java:**
```java
public interface DoacaoFinanceiraService {
    DoacaoFinanceiraDTO criar(DoacaoFinanceiraDTO dto);
    List<DoacaoFinanceiraDTO> listarTodas();
}
```
