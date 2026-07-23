# Design: Listas de Vendas e Deleção a partir do Caixa

## 1. Objetivo

Permitir que o usuário, a partir da tela principal do Caixa (`CaixaDashboardScreen`),
clique nos cards de **Bazar**, **Vendas Avulsas** e **Doações** para visualizar
listas detalhadas, com possibilidade de ver os itens de cada venda e deletar
registros (vendas e doações). Também adicionar deleção na lista de Fiados.

## 2. Backend — Novos Endpoints

### 2.1 VendaService / VendaController

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/vendas/bazar` | Lista todas as vendas com `evento_id IS NOT NULL` |
| GET | `/api/vendas/avulsas` | Lista todas as vendas com `evento_id IS NULL` |
| DELETE | `/api/vendas/{vendaId}` | Deleta fisicamente uma venda |

**Mudanças na `VendaDTO`:**
- Adicionar campo `Long eventoId` (opcional, null para avulsas)
- Adicionar campo `String eventoNome` (opcional, null para avulsas)

**VendaService.java** — novos métodos:
```java
List<VendaDTO> listarVendasBazar();
List<VendaDTO> listarVendasAvulsas();
void deletarVenda(Long vendaId);
```

**VendaQueryController.java** — adicionar:
```java
@GetMapping("/bazar")
public List<VendaDTO> listarBazar() { return service.listarVendasBazar(); }

@GetMapping("/avulsas")
public List<VendaDTO> listarAvulsas() { return service.listarVendasAvulsas(); }
```

**VendaController.java** ou **VendaQueryController.java** — adicionar:
```java
@DeleteMapping("/{vendaId}")
public ResponseEntity<Void> deletar(@PathVariable Long vendaId) {
    service.deletarVenda(vendaId);
    return ResponseEntity.noContent().build();
}
```

### 2.2 DoacaoFinanceiraService

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| DELETE | `/api/doacoes-financeiras/{id}` | Deleta fisicamente uma doação financeira |

**DoacaoFinanceiraController.java** — adicionar:
```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> deletar(@PathVariable Long id) {
    service.deletar(id);
    return ResponseEntity.noContent().build();
}
```

**DoacaoFinanceiraService.java** — adicionar:
```java
void deletar(Long id);
```

## 3. Mobile — Novas Rotas e Telas

### 3.1 Rotas (Screen.kt)

```kotlin
object BazarVendas : Screen("bazar_vendas")
object AvulsaVendas : Screen("avulsa_vendas")
object DoacaoFinanceiraLista : Screen("doacao_financeira_lista")
```

### 3.2 AppNavigation.kt

Adicionar ao NavHost:
```kotlin
composable(Screen.BazarVendas.route) {
    VendaListaScreen(navController, tipo = "bazar")
}
composable(Screen.AvulsaVendas.route) {
    VendaListaScreen(navController, tipo = "avulsa")
}
composable(Screen.DoacaoFinanceiraLista.route) {
    DoacaoFinanceiraListScreen(navController)
}
```

### 3.3 VendaListaScreen (nova, genérica)

Arquivo: `VendaListaScreen.kt`

- Recebe `navController: NavController` e `tipo: String` ("bazar" | "avulsa")
- Usa `VendaListaViewModel` que carrega vendas conforme o tipo
- **Card de venda**: nome do cliente, valor total, forma de pagamento, status, nome do evento (se bazar)
- **Ao clicar na venda**: abre `ModalBottomSheet` com `VendaDetalheContent` (já existente, que mostra itens)
- **Botão de deletar**: ícone de lixeira no card ou no bottom sheet, abre `AlertDialog` de confirmação, chama `viewModel.deletarVenda(id)` e recarrega lista
- **Pull-to-refresh** (opcional)
- Exibe loading, erro e lista vazia

### 3.4 DoacaoFinanceiraListScreen (nova)

Arquivo: `DoacaoFinanceiraListScreen.kt`

- Usa `CaixaViewModel` (compartilhado com o dashboard via lifecycle reload) ou ViewModel próprio
- Lista todas as doações financeiras (já disponíveis via `DoacaoFinanceiraApiService.listar()`)
- Card: valor, forma de pagamento, nome do doador, data
- **Botão de deletar**: confirmação via `AlertDialog`, chama endpoint DELETE e recarrega

### 3.5 CaixaDashboardScreen — Cards Clicáveis

Modificar os três `StatCard` (Bazar, Vendas Avulsas, Doações) para serem clicáveis:

```kotlin
StatCard(
    title = "Bazar",
    value = consolidado.totalBazar,
    modifier = Modifier.weight(1f).clickable {
        navController.navigate(Screen.BazarVendas.route)
    }
)
```

O card de Fiado já é clicável e navega para `Screen.Fiados.route`.

### 3.6 FiadoListScreen — Adicionar Deleção

- Adicionar botão de deletar (ícone de lixeira) em cada `FiadoCard`
- Ao clicar, abrir `AlertDialog` de confirmação
- Chamar `viewModel.deletarFiado(vendaId)` que faz DELETE no backend
- Recarregar lista após sucesso

### 3.7 VendaListaViewModel (novo)

- `carregarVendas(tipo: String)` — chama endpoint bazar ou avulsa
- `deletarVenda(vendaId: Long)` — chama DELETE e recarrega
- `carregarVendaDetalhe(vendaId: Long)` — carrega venda por ID para exibir no bottom sheet
- `limparVendaDetalhe()` — limpa o state do detalhe

### 3.8 Modificações no CaixaViewModel

- `deletarFiado(vendaId: Long)` — chama `vendaApiService.deletarVenda(vendaId)` e recarrega dados

### 3.9 Modificações na API/Repository

**VendaApiService.kt** — adicionar:
```kotlin
@GET("api/vendas/bazar")
suspend fun listarVendasBazar(): List<Venda>

@GET("api/vendas/avulsas")
suspend fun listarVendasAvulsas(): List<Venda>

@DELETE("api/vendas/{id}")
suspend fun deletarVenda(@Path("id") vendaId: Long)
```

**DoacaoFinanceiraApiService.kt** — adicionar:
```kotlin
@DELETE("api/doacoes-financeiras/{id}")
suspend fun deletar(@Path("id") id: Long)
```

**DoacaoFinanceiraRepository.kt** — adicionar:
```kotlin
suspend fun deletar(id: Long): Result<Unit>
```

**DoacaoFinanceiraRepositoryImpl.kt** — implementar.

### 3.10 Fake Services (ambiente mock)

Atualizar `FakeVendaApiService` e `FakeDoacaoFinanceiraApiService` com implementações
mock dos novos endpoints (lista em memória, deleção por remoção da lista mockada).

## 4. Fluxo de Deleção

```
Usuário clica em deletar
→ AlertDialog: "Tem certeza que deseja excluir?"
→ Confirmar → ViewModel.deletarX(id)
→ Backend: DELETE /api/vendas/{id} ou DELETE /api/doacoes-financeiras/{id}
→ Sucesso (204) → ViewModel recarrega lista
→ Falha → Exibir snackbar com erro
```

## 5. Dependências

- Backend: 4 novos endpoints, alteração na `VendaDTO`
- Mobile: 2 novas telas, 1 novo ViewModel, modificações em 3 repositórios/APIs, 3 novas rotas

## 6. Não Escopo

- Edição de vendas ou doações (apenas visualização e deleção)
- Relatórios ou exportação
- Deleção em massa
