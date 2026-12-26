# Projeto Mamãe Contente — Regras de Engenharia e Fluxo Operacional

Este arquivo define as regras permanentes do repositório **Projeto Mamãe Contente** (Monorepo: Backend Java 21 / Spring Boot 3.4 / Oracle 23c / Flyway / Keycloak 26 / Nginx + Mobile Android Kotlin / Jetpack Compose / Hilt / Retrofit).

## 1. Fluxo Oficial de Trabalho

1. **Fase 0 (Estabilização da `master`):** antes de novas features, corrigir bugs funcionais, técnicos, estruturais e de usabilidade, alinhar CI/CD/infra e estabelecer cobertura de testes em Backend e Mobile em ondas pequenas e revisáveis (use a skill `mamae-stabilization-audit`).
2. **Ciclo Padrão (após estabilização):**
   - Criar branch dedicada (`feature/<escopo>`, `fix/<escopo>`, `refactor/<escopo>`, `docs/<escopo>`) a partir da `master`. Nunca commitar direto na `master`.
   - Crescimento **vertical (Backend + Mobile juntos)** para manter contratos DTO/API sincronizados.
   - Planejar com `superpowers:brainstorming` + `superpowers:writing-plans` para demandas não triviais.
   - Implementar seguindo **TDD** (`superpowers:test-driven-development`), **Clean Code**, **SOLID** e **Design Patterns apenas quando resolvem dor real** (sem over-engineering).
   - Validar localmente: testes Backend (`mvn verify`), testes Mobile (`gradlew testDevDebugUnitTest` + Compose UI) e homologação local em Emulador / Físico via USB (`mamae-mobile-qa-usability`).
   - Sincronizar documentação viva afetada (`mamae-docs-sync`).
   - Abrir PR no GitHub (`gh`) e acionar o **Agente Revisor independente** (`mamae-pr-reviewer`).
   - Só fazer merge na `master` após parecer `APROVADO` e verificação final (`superpowers:verification-before-completion`).

## 2. Roteamento Inteligente de Modelos (Subagentes)

Ao delegar tarefas via `invoke_subagent`, escolha o modelo adequado ao custo e complexidade da operação:

| Perfil (`Model`) | Quando usar |
| :--- | :--- |
| **`flash` / `flash_lite`** | Varredura de arquivos, sincronização de Mermaid (DER/Casos de Uso), atualização de Manual de Usabilidade (`mamae-docs-sync`), triagem de logs Docker/ADB e checklists repetitivos de clique. |
| **`inherit`** *(modelo principal)* | Implementação fullstack com TDD (Java/Kotlin), refatoração Clean Code/SOLID, testes unitários e Compose UI. |
| **`pro`** | **Agente Revisor de PR/MR** (`mamae-pr-reviewer`), auditoria de segurança/RBAC/concorrência de estoque, diagnóstico de bugs complexos e decisões arquiteturais. |

## 3. Ecossistema de Plugins e MCPs (Uso Obrigatório no Escopo Certo)

* **Superpowers:** processo base (`brainstorming`, `writing-plans`, `test-driven-development`, `systematic-debugging`, `requesting-code-review`, `verification-before-completion`, `finishing-a-development-branch`).
* **Context7 (`context7_context7`):** consultar documentação oficial atualizada de Spring Boot 3.4, Jetpack Compose, Keycloak 26, Oracle 23c, Flyway e Maestro antes de refatorar ou adotar novas APIs.
* **GitHub (`gh` CLI):** PRs, diffs, comentários de revisão, GitHub Actions (`ci.yml`/`deploy.yml`) e merges.
* **Android CLI (`android-cli`, `android-device-hub`, `compose-preview`) + `mobile-mcp` + Maestro:** build Android, Compose Preview rápido, emulador/aparelho físico via `adb reverse`, testes de clique/UI e screenshots.
* **Mozark (`mozark_mozark`):** testes mobile em dispositivos Android reais em nuvem e RCA (Root Cause Analysis) em marcos de homologação.
* **Figma (`figma_figma`):** validação visual, Design System oficial e prototipação de telas do projeto.
* **Chrome DevTools (`chrome-devtools`):** inspeção/debug do Console Keycloak (`localhost:8081`), Actuator/Swagger/Nginx e cookies/OAuth2.
* **Docker MCP (`docker`):** gestão e logs da stack local (`oracle-db`, `keycloak`, `backend`, `nginx`).
* **Oracle SQLcl MCP (`oracle-sqlcl`):** inspeção de schema real no Oracle 23c, validação das migrations Flyway (`V1`–`V7`) e integridade de dados.

## 4. Limites de Qualidade e Segurança

* **TDD:** obrigatório em Backend (services, controllers, RBAC) e em ViewModels/Repositories/Mappers do Mobile. Em telas Compose, testar comportamento, cliques e acessibilidade.
* **RBAC:** todo novo endpoint precisa de teste explícito validando permissões das roles (`ADMIN`, `COMERCIAL`, `ONG`).
* **Evidência obrigatória no PR:** nenhuma mudança de UI sobe sem screenshot/evidência de clique e atualização do Manual de Usabilidade quando o fluxo do usuário mudar.
* **Comunicação:** responder sempre em português (PT-BR); commits seguindo Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`).
* **Nota operacional (Windows / PowerShell 5.1):** sempre colocar aspas em flags Maven com vírgula (ex.: `mvn test "-Dtest=ClasseA,ClasseB"`) para evitar quebra de parser no PowerShell. Ao rodar `gradlew.bat` localmente (onde `JAVA_HOME` padrão é JDK 21 para o Backend), passar `"-Dorg.gradle.java.home=C:/Program Files/Java/jdk-17"` para compatibilidade com Kapt/Android. Ao rodar `maestro` no Windows, definir `$env:JAVA_TOOL_OPTIONS = "-Dfile.encoding=UTF-8"` para leitura correta de textos acentuados em PT-BR nos arquivos `.yaml`.

## 5. Melhoria Contínua do Ecossistema (Retrospectiva por Onda/Fase)

Ao concluir cada onda da Fase 0, cada marco/fase relevante ou sempre que surgir atrito operacional no fluxo:
* Revisar o uso real das **skills**, **plugins**, **MCPs** e do **roteamento de modelos** (`flash` / `inherit` / `pro`).
* Propor proativamente melhorias concretas ao usuário antes da próxima onda/fase:
  - **Refinar** skills/regras que geraram atrito ou lacunas;
  - **Criar** novas skills ou configurar novos MCPs/plugins quando surgir dor recorrente;
  - **Remover ou desativar** ferramentas, plugins ou passos burocráticos que não entregaram valor real.
* Só aplicar alterações estruturais no ecossistema após validação do usuário.

