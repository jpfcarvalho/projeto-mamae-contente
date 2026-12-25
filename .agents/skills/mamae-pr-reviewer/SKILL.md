---
name: mamae-pr-reviewer
description: >-
  Use when a branch is ready for Pull Request or Merge Request review before merging into master,
  or when an independent code, architecture, security, and usability review is needed on changes
  in Projeto Mamae Contente.
---

# Agente Revisor de PR/MR — Mamãe Contente

Executa uma revisão independente e rigorosa em **contexto limpo** antes de qualquer merge na `master`.

## 1. Modelo Obrigatório

* Sempre despache esta revisão via `invoke_subagent` com **`Model: "pro"`** e `TypeName: "research"` (ou `"self"` se precisar rodar comandos de verificação) para garantir independência de quem escreveu o código.

## 2. Ferramentas e MCPs Utilizados

* **GitHub (`gh` CLI):** ler diff do PR (`gh pr diff`), status do CI (`gh pr checks`) e publicar o parecer (`gh pr comment` / `gh pr review`).
* **Context7 (`context7_context7`):** validar se APIs de Spring Boot 3.4, Jetpack Compose, Keycloak 26 ou Oracle 23c estão sendo usadas de forma atual e segura.
* **Superpowers (`requesting-code-review`, `verification-before-completion`):** garantir evidência real de execução antes de aprovar.

## 3. Checklist de Revisão (Obrigatório)

1. **Arquitetura, Clean Code & SOLID:**
   - Responsabilidades bem separadas (Controller → Service → Repository no Back; Screen → ViewModel → Repository → ApiService no Mobile).
   - Design Patterns usados apenas onde agregam clareza (sem over-engineering).
   - Sem código morto, duplicações (ex.: telas/ViewModels residuais) ou cores/strings hardcoded onde deveria haver tema/recurso.
   - **Armadilhas de Jetpack Compose:** verificar `remember` / `derivedStateOf` sem chaves capturando variáveis locais comuns, evitar escrita direta de `MutableState` durante a composição e validar contraste/colisão de tokens em `Theme.kt` sempre que alterar cores em telas Compose.
2. **TDD e Cobertura de Testes:**
   - Mudanças no Backend têm testes unitários/integração passando (`mvn verify`).
   - Mudanças em ViewModels/Repositories no Mobile têm testes unitários JVM passando.
   - Mudanças em telas Compose possuem testes de comportamento/clique ou evidência de homologação.
3. **Contrato Backend ↔ Mobile:**
   - DTOs Java batem 1:1 com data classes Kotlin (tipos, nulabilidade, paginação `PageResponse<T>`, nomes de campos).
   - `Fake*ApiService` do flavor `mock` atualizado junto com o `ApiService` real.
4. **Segurança & RBAC:**
   - Endpoints protegidos corretamente para `ADMIN`, `COMERCIAL` e `ONG`.
   - Nenhuma credencial, segredo ou senha hardcoded em código, `docker-compose.yml` ou YAML.
5. **Usabilidade, Evidências & Docs:**
   - Se alterou UI: contém evidência de teste de clique/screenshot no PR e atualização do manual em `docs/04-manual-usabilidade/` (quando o fluxo mudar).
   - Se alterou schema/fluxo crítico: `mamae-docs-sync` foi executado.

## 4. Formato do Parecer Final

Emita sempre um veredito objetivo:
* **Status:** `APROVADO` ou `AJUSTES NECESSÁRIOS`
* **Bloqueadores (P0/P1):** lista com arquivo e linha exata (`file:line`) — impede merge.
* **Melhorias Sugeridas (P2):** opcionais, não impedem merge.
* **Verificação:** resumo dos testes e checks confirmados.
