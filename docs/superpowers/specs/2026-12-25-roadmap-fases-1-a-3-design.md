# Roadmap de Engenharia — Fases 1 a 3 (Projeto Mamãe Contente)

**Data:** 2026-12-25  
**Status:** Aprovado  
**Base:** `master` estabilizada ao fim da Fase 0 (`42a78b4`)

---

## Contexto e Motivação

Após a estabilização da Fase 0 (CI Backend + Mobile, remoção de código morto, tema WCAG, 5 suítes Mobile, emulador homologado e docs sincronizadas), uma auditoria arquitetural (`pro`) identificou:
1. O núcleo transacional está corretamente no Backend, mas o Mobile tem acoplamento direto à camada HTTP (`CaixaViewModel`/`VendaListaViewModel` injetando `VendaApiService`), divergência de cálculo financeiro (`valorTotal` vs `valorPago`), paginação truncada em 20 itens e ausência de gate de cobertura na pipeline.
2. O **Módulo ONG** está cru e possui bloqueadores de uso real (`AdicionarItemDialog` exigindo ID numérico, `PrimaryButton` espremendo botão em `KitDetailScreen`, erros silenciados e data sem máscara em `GestanteFormScreen`, filtros ociosos em `DoacaoListagemScreen`).
3. **PDV Offline-First** tem 0% de infraestrutura atual e exige fundação de idempotência (`client_request_id` UUID `UNIQUE`), concorrência de estoque (`@Version`/`PESSIMISTIC_WRITE`) e separação DTO ↔ Room ↔ Domain antes de ser construído.

---

## Recorte Oficial das 3 Fases

### Fase 1 — Maturidade Operacional, Arquitetura, Cobertura & Homologação E2E
* **Onda 1.1 (Qualidade, Cobertura & Requisitos):**
  * Atualizar `docs/01-requisitos/lista-de-requisitos.md` para v2.0.
  * Configurar **JaCoCo** no Backend (`pom.xml` com `check` + relatório) e no Mobile (`jacocoTestDevDebugUnitTestReport`), validados no `ci.yml` com upload de relatórios.
  * Corrigir brechas críticas com TDD: `@Valid` em `VendaDTO.itens` + `@DecimalMin("0.00")` em `ItemVendaRequestDTO.precoPraticado`, `DataIntegrityViolationException` → `409 Conflict` em `GlobalExceptionHandler`, e atualização de `KEY_EXPIRES_AT` em `AuthInterceptor.doRefresh()`.
* **Onda 1.2 (Arquitetura & Paginação Real):**
  * Criar `VendaRepository` (remover `VendaApiService` dos ViewModels), unificar `FormatUtils`/`CurrencyUtils` (`BigDecimal` + separador de milhar), corrigir divergência `valorPago` em `VendaListagemScreen`, implementar paginação real/scroll infinito nas 5 listagens (`RNF002`) e ajustes de UX no `CaixaDashboardScreen` (padding FAB + `RadioButton` `48dp`).
* **Onda 1.3 (Homologação E2E Real & Relatório de Usabilidade):**
  * Subir stack real (Docker + Oracle 23c + Keycloak 26 + Mobile `devDebug` + USB `adb reverse`), executar jornada completa com `mobile-mcp`/`figma`/`mobbin` e produzir o Relatório Vivo de Usabilidade e Fluidez.

### Fase 2 — Revitalização do Módulo ONG & Polimento de Usabilidade
* **Onda 2.1 (Kits):** seletor pesquisável de `ItemDoacao` (substituindo ID numérico), fix de layout em `KitDetailScreen`, confirmação de entrega, proteção contra exclusão de kit entregue e preenchimento de `nomeBebe`/`dataNascimento`.
* **Onda 2.2 (Gestantes & Doações):** `DatePicker` (`dd/MM/yyyy`) + exibição de erros em `GestanteFormScreen`, tela de detalhe/histórico de kits da gestante, filtros de Doação (`categoria`/`tamanho`/`gênero`), `Genero.descricao`, RBAC visível na UI da ONG e saída do módulo (`onExit`).
* **Onda 2.3 (Fluidez & Padrão Mobile):** corrigir itens priorizados no Relatório E2E da Fase 1 + ampliar testes + atualizar Manual de Usabilidade.

### Fase 3 — PDV Offline-First + Sincronização Automática
* **Onda 3.1 (Backend Idempotente & Concorrência):** migration `client_request_id` (`UNIQUE`) + `data_venda_cliente`, lock de estoque (`@Version`/`PESSIMISTIC_WRITE`) e política explícita de reconciliação de conflito de estoque/evento encerrado.
* **Onda 3.2 (Mobile Local-First):** separar DTO ↔ Room ↔ Domain, **Room** (cache de catálogo + Outbox `pending_operations`) + **WorkManager** com retry/backoff e refresh de token na reconexão.
* **Onda 3.3 (UX Offline & QA Modo Avião):** badge de vendas pendentes, sync manual, testes em modo avião no emulador/USB + docs (Sequência Offline + Manual).

---

## Governança por Onda
Cada onda segue estritamente `GEMINI.md`: **Branch dedicada → TDD → Build/Testes + JaCoCo → Agente Revisor independente (`pro`) → PR no GitHub com CI verde → Merge na `master` → Retrospectiva do ecossistema**.
