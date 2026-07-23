# Task 5: Backend — Add endpoints to Controllers

**Files:**
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/VendaQueryController.java`
- Modify: `backend/src/main/java/com/projeto/mamaecontente/controller/DoacaoFinanceiraController.java`

**Steps:**

### VendaQueryController.java
Add these 3 endpoints:

```java
@GetMapping("/bazar")
public List<VendaDTO> listarBazar() {
    return service.listarVendasBazar();
}

@GetMapping("/avulsas")
public List<VendaDTO> listarAvulsas() {
    return service.listarVendasAvulsas();
}

@DeleteMapping("/{vendaId}")
public ResponseEntity<Void> deletar(@PathVariable Long vendaId) {
    service.deletarVenda(vendaId);
    return ResponseEntity.noContent().build();
}
```

Add import: `import org.springframework.http.ResponseEntity;` and `import java.util.List;`

### DoacaoFinanceiraController.java
Add this endpoint:

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> deletar(@PathVariable Long id) {
    service.deletar(id);
    return ResponseEntity.noContent().build();
}
```

Add import: `import org.springframework.http.ResponseEntity;`

### Verify & Commit
3. Run `mvn compile -q`
4. Commit
