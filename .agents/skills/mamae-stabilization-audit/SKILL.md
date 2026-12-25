---
name: mamae-stabilization-audit
description: >-
  Use during Phase 0 stabilization of Projeto Mamae Contente to systematically audit, prioritize,
  and fix functional, usability, UI, technical, structural, CI/CD, and test-coverage issues on
  master before starting new feature development.
---

# Auditoria e Estabilização da Baseline — Mamãe Contente (Fase 0)

Guia a estabilização completa do projeto em **ondas pequenas e mergeáveis** antes de evoluir novas funcionalidades.

## 1. Roteamento de Modelos

* **`flash`:** levantamento de arquivos, mapeamento de telas sem teste, busca de duplicidades/inconsistências e atualização de docs.
* **`inherit`:** correção de bugs com TDD, refatoração estrutural (Clean Code/SOLID) e criação de suítes de testes Back + Mobile.
* **`pro`:** auditoria de segurança/RBAC, revisão de concorrência/transações (estoque/caixa/kit) e parecer final de cada onda (`mamae-pr-reviewer`).

## 2. Ferramentas, Plugins e MCPs Integrados

* **Superpowers:** `systematic-debugging` (antes de qualquer fix), `test-driven-development` (teste que reproduz o bug antes da correção) e `verification-before-completion`.
* **GitHub (`gh` CLI):** inspecionar e corrigir `ci.yml` (incluir build/test mobile) e `deploy.yml` (alinhar branch `master`), e gerenciar os PRs de cada onda.
* **Docker MCP (`docker`) + Oracle SQLcl MCP (`oracle-sqlcl`):** validar subida limpa da stack local, corrigir conflitos de variáveis (`docker-compose.yml` vs `application-prod.yaml`), healthchecks e migrations Flyway (`V1`–`V7`).
* **Context7 (`context7_context7`):** checar boas práticas atuais de Spring Boot 3.4, Jetpack Compose, Hilt, Keycloak 26 e Testcontainers.
* **Chrome DevTools (`chrome-devtools`):** validar autenticação/realm no Keycloak Admin (`localhost:8081`) e health/endpoints via Nginx.
* **Android CLI (`android-cli`, `android-device-hub`, `compose-preview`) + `mobile-mcp` + Maestro:** compilar, testar e homologar cada módulo mobile estabilizado.

## 3. Ondas Recomendadas de Estabilização

1. **Onda 1 — Higiene de Repositório, Infra e CI/CD:**
   - Revisar e commitar/organizar o WIP atual na `master`.
   - Corrigir conflito `SPRING_DATASOURCE_*` vs `DATABASE_*` em `application-prod.yaml` e senha hardcoded no healthcheck do Oracle.
   - Alinhar `ci.yml` (Backend + Mobile) e `deploy.yml` (branch `master`), e atualizar `ANCHORED_SUMMARY.md`.
2. **Onda 2 — Auditoria Estrutural, Técnica e Funcional por Módulo:**
   - Auditar módulo a módulo (Back + Mobile juntos): `Auth/Keycloak` → `Comercial (Artesanato/Bazar/PDV)` → `Financeiro (Caixa/Fiado/Doação Financeira)` → `ONG (Item Doação/Gestante/Kit)` → `Admin`.
   - Eliminar código morto/telas duplicadas (ex.: verificar `VendaListagemScreen` vs `VendaListaScreen`), padronizar tratamento de erros e regras de negócio.
3. **Onda 3 — Cobertura de Testes (Back + Mobile) e Homologação Local:**
   - Garantir testes unitários nos 16 ViewModels + Repositories do Mobile e suíte Compose UI / Maestro nos fluxos críticos.
   - Rodar homologação completa no emulador + aparelho físico via USB (`mamae-mobile-qa-usability`) e sincronizar toda a documentação (`mamae-docs-sync`).

## 4. Critério de Saída da Fase 0

A `master` é considerada estabilizada apenas quando:
* `mvn verify` (Backend) e `gradlew testDevDebugUnitTest` + build `assembleDevDebug` (Mobile) passam sem falhas no CI.
* Fluxos críticos de `ADMIN`, `COMERCIAL` e `ONG` foram homologados com clique real no emulador/USB.
* Documentação base (DER/MER, Domínio, Casos de Uso, Sequência crítica e Manual de Usabilidade inicial) está atualizada.
