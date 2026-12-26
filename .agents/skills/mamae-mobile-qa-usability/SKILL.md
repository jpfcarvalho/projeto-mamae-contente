---
name: mamae-mobile-qa-usability
description: >-
  Use when running local homologation on Android emulator or physical USB device, executing UI click
  and navigation tests, auditing mobile usability and accessibility, comparing screens against Figma
  or Mobbin patterns, or updating the usability manual for Projeto Mamae Contente.
---

# QA Mobile, Testes de Clique e Usabilidade — Mamãe Contente

Conduz homologação local (emulador + físico via USB), testes automatizados de clique/interface, auditoria de usabilidade e atualização da documentação viva de uso para as voluntárias da ONG.

## 1. Roteamento de Modelos

* **`flash`:** execução de checklists repetitivos de clique, captura de screenshots e atualização do texto do manual de usabilidade.
* **`inherit`:** escrita de testes Compose UI (`androidTest`), fluxos Maestro (`.maestro/`) e correções de interface/acessibilidade.
* **`pro`:** diagnóstico de falhas complexas de navegação/estado ou auditoria profunda de fluxos críticos (PDV/Caixa/Kit).

## 2. Ferramentas, Plugins e MCPs Integrados

| Camada | Ferramenta / MCP | Uso |
| :--- | :--- | :--- |
| **Stack Local** | **Docker MCP (`docker`)** | Subir/verificar `oracle-db`, `keycloak`, `backend`, `nginx` e ler logs de erro durante a homologação. |
| **Debug Auth/API** | **Chrome DevTools (`chrome-devtools`)** | Inspecionar Console do Keycloak (`localhost:8081`), Actuator `/actuator/health` e sessões/tokens OAuth2. |
| **Emulador & USB** | **Android CLI (`android-cli`, `android-device-hub`, `compose-preview`)** | Renderizar `@Preview`, gerenciar AVDs, espelhar tela e inspecionar layout (`android layout` / `android screen`). |
| **Cliques & E2E Local** | **`mobile-mcp` + Maestro (`C:\maestro`)** | Simular cliques reais, digitação, scroll, validar árvores de elementos e gravar evidências por fluxo. |
| **Devices Reais (Nuvem)** | **Mozark (`mozark_mozark`)** | Em marcos maiores de homologação, rodar suítes Appium/Optics em aparelhos Android reais e gerar RCA. |
| **Design & UX** | **Figma (`figma_figma`) + Mobbin (`mobbin_mobbin`)** | Comparar telas Compose com os protótipos do Figma; buscar referências reais de UX no Mobbin ao redesenhar fluxos difíceis. |

## 3. Preparação de Ambiente (Homologação Dupla: `mockDebug` + `usbDebug` Real)

* **Estratégia recomendada (separar UI de integração real):**
  1. **`mockDebug` (`assembleMockDebug`):** valida rapidamente layout, acessibilidade, fluxos, textos e regressões visuais sem depender de rede/Keycloak/Oracle.
  2. **`usbDebug` (`assembleUsbDebug`):** valida login OAuth2 real, paginação Spring Boot (`VIA_DTO`), RBAC e persistência no Oracle usando `BASE_URL=http://localhost:8080/` e `KEYCLOAK_URL=http://localhost:8081` via ADB reverse:
     ```powershell
     adb reverse tcp:8080 tcp:8080
     adb reverse tcp:8081 tcp:8081
     ```
* **Emulador (`dev` flavor):** usa `http://10.0.2.2:8080/` (backend) e `10.0.2.2:8081` (Keycloak).
* **Capturas de tela no Windows (PowerShell 5.1):**
  - Usando `mobile-mcp` (`mobile_save_screenshot`): salvar primeiro em `$env:TEMP\<nome>.png` (diretório temporário autorizado do MCP) e copiar com `Copy-Item` para `docs/04-manual-usabilidade/evidencias/`.
  - Usando `adb` direto: salvar em `/data/local/tmp/<nome>.png` via `adb shell screencap -p` e puxar com `adb pull` (nunca usar `adb exec-out screencap -p > arquivo.png` no PowerShell, pois corrompe o binário PNG).

## 4. Checklist de Teste de Clique e Usabilidade

Para cada tela/fluxo homologado, validar:
1. **Fluxo funcional (cliques reais):** todos os botões, abas, FABs, buscas, pull-to-refresh, confirmações de exclusão e botão voltar funcionam sem travar ou perder estado.
2. **Estados obrigatórios:** `Idle`, `Loading`, `Empty` (estado vazio claro e amigável) e `Error` (mensagem compreensível em português + ação de tentar novamente).
3. **Acessibilidade & Ergonomia (voluntárias da ONG):**
   - Alvos de toque ≥ `48dp`.
   - `contentDescription` presente em ícones interativos.
   - Contraste legível seguindo `MaterialTheme.colorScheme` (zero cores hardcoded).
   - Mínimo de cliques possível nos fluxos frequentes (PDV, registro de doação, montagem de kit).
4. **Fidelidade Visual:** comparar screenshot real com protótipo no **Figma** (e consultar **Mobbin** quando identificar atrito de UX).

## 5. Saídas Obrigatórias (Documentação Viva)

* **Para o PR/MR:** resumo objetivo dos fluxos testados + screenshots antes/depois (ou evidência de execução Maestro/Compose UI).
* **Para o Repositório:** atualizar `docs/04-manual-usabilidade/<modulo>.md` com passo a passo simples (linguagem para voluntárias da ONG), capturas principais e dúvidas comuns.
