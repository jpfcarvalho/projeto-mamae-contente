---
name: mamae-docs-sync
description: >-
  Use when database migrations, domain entities, critical business flows, UI screens, or Figma
  mockups change in Projeto Mamae Contente and living documentation (DER/MER, domain diagram,
  use cases, sequence diagrams, or usability manual) must be kept in sync.
---

# Sincronização de Documentação Viva — Mamãe Contente

Mantém a documentação de engenharia e usabilidade sempre fiel ao código real, sem gerar burocracia desnecessária.

## 1. Roteamento de Modelos

* Delegar geração e atualização de diagramas Mermaid e textos de manual para subagente **`Model: "flash"`** (rápido e econômico).
* Usar **`inherit`** apenas quando houver dúvida de regra de negócio ou arquitetura.

## 2. Ferramentas e MCPs Integrados

* **Oracle SQLcl MCP (`oracle-sqlcl`):** inspecionar tabelas, chaves estrangeiras e constraints reais no Oracle 23c para validar o DER/MER contra o banco vivo.
* **Figma (`figma_figma` + `figma-generate-diagram` / `figma-generate-design`):** atualizar ou gerar diagramas no FigJam e sincronizar mockups de telas por marco/módulo.
* **GitHub (`gh` CLI):** linkar os arquivos atualizados na descrição do PR/MR sem duplicar o manual inteiro dentro do PR.

## 3. Mapa de Artefatos (O que manter vivo vs. O que evitar)

| Artefato | Local no Repo | Fonte da Verdade | Regra de Atualização |
| :--- | :--- | :--- | :--- |
| **DER / MER** | `docs/02-modelagem/modelo-er.md` | Migrations Flyway (`V1`–`Vn`) + `oracle-sqlcl` | Atualizar sempre que houver nova migration ou alteração de tabela/FK. |
| **Diagrama de Domínio** | `docs/02-modelagem/diagrama-classes.md` | Entidades JPA + Bounded Contexts (`Comercial`, `ONG`, `Admin`) | Manter enxuto com entidades centrais e relacionamentos (evitar listar todos os DTOs/ViewModels). |
| **Casos de Uso** | `docs/01-requisitos/` | Controllers + fluxos por perfil (`ADMIN`, `COMERCIAL`, `ONG`) | Atualizar ao criar/alterar permissão ou jornada de negócio. |
| **Diagramas de Sequência** | `docs/02-modelagem/sequencia/` | Fluxos críticos apenas | Criar/atualizar **somente** para fluxos complexos (Auth/Refresh 401, Venda PDV + Estoque + Caixa/Fiado, Montagem/Entrega de Kit). **Não criar** para CRUD simples. |
| **Mockups Figma** | `docs/03-prototipos/` + Figma | Telas Compose + `figma_figma` | Sincronizar por marco/módulo (não travar bugfix pequeno). |
| **Manual de Usabilidade** | `docs/04-manual-usabilidade/` | Telas Compose + evidências de QA | Linguagem clara para voluntárias da ONG; atualizar sempre que mudar fluxo de tela. |

## 4. Verificação

* Conferir se todos os blocos Mermaid renderizam sem erro de sintaxe (aspas em rótulos com parênteses/colchetes).
* Manter `ANCHORED_SUMMARY.md` e `README.md` coerentes com a stack real (Java 21, Spring Boot 3.4, Oracle 23c, Keycloak 26, Kotlin/Compose).
