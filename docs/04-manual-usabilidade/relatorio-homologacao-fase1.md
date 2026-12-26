# Relatório Vivo de Homologação, Usabilidade e Fluidez — Fase 1 (Onda 1.3)

**Data:** 25/12/2026  
**Dispositivo Real:** Samsung Galaxy S24+ (`SM-S926B`, Android 17, USB `RQCY205QYWB`)  
**Ferramentas:** `mobile-mcp` + `docker` MCP (`mamae-contente-keycloak` ativo) + `mockDebug`  
**Escopo Homologado:** Login → Seleção de Módulo → Comercial (Home, Bazar/Eventos, Caixa Dashboard) → ONG (Doações, Gestantes, Kits, Detalhe do Kit)

---

## 1. Resumo Executivo

A homologação com cliques reais no **Galaxy S24+** comprovou o funcionamento dos fixes das Ondas 1.1 e 1.2 (`R$ 1.250,00` com separador de milhar, `AuthManager` preservando sessão ao reabrir o app, chips `AGENDADO` em `InfoBlue` e `OCORRENDO` em `BrownPrimary`, tema bege no Login), **e expôs 10 achados concretos de usabilidade, fluidez e interface** — sendo **3 bloqueadores P0/P1** que alimentam diretamente a **Fase 2**.

---

## 2. Achados Priorizados (com Evidência Real do S24+)

### 🔴 Críticos (P0 / P1 — Corrigir prioritariamente na Fase 2)

| # | Severidade | Tela / Arquivo | Problema Comprovado no S24+ | Ação Recomendada (Fase 2) |
| :--- | :---: | :--- | :--- | :--- |
| **U1** | **P0** | `KitDetailScreen.kt` (`09-ong-kit-detail.png`) | Botão **"Adicionar Item" sumiu completamente (largura 0px)** porque `PrimaryButton("Entregar Kit")` aplica `fillMaxWidth()` dentro da mesma `Row`. Impossível adicionar itens a um kit no aparelho real. | Remover `fillMaxWidth()` interno ou usar `weight(1f)` em ambos os botões (ou empilhar com espaçamento claro). |
| **U2** | **P0** | `KitDetailScreen.kt` (`AdicionarItemDialog`) | Mesmo corrigindo U1, o dialog pede **ID numérico** do item de doação em texto livre. Inviável para voluntárias. | Substituir por seletor pesquisável de `ItemDoacao` exibindo nome, categoria, tamanho, gênero e saldo disponível. |
| **U3** | **P1** | `ComercialNavigation.kt` / `OngNavigation.kt` / `AdminNavigation.kt` | **Sem botão para trocar de módulo** e pressionar `BACK` no sistema **fecha o app para o Launcher** em vez de voltar para `ModuleSelectionScreen` (`onExit` nunca é chamado). | Conectar `onExit` em um ícone/ação `"Trocar módulo"` na TopBar da tela inicial de cada módulo e interceptar `BackHandler` na raiz do módulo. |
| **U4** | **P1** | `HomeScreen.kt` (`03-comercial-home.png`) | Card de ação rápida **"Nova Doação"** dentro do Módulo Comercial aponta para o fluxo legado de item de doação (ONG), cujo endpoint exige role `ONG` e rota foi removida de `ComercialNavigation`. | Direcionar `"Nova Doação"` no Comercial para o modal/tela de **Doação Financeira** (ou remover caso o atalho pertença ao Caixa). |

### 🟠 Médios — Fluidez, Padrão Visual e Ergonomia Mobile (P2)

| # | Severidade | Tela / Arquivo | Problema Comprovado no S24+ | Ação Recomendada (Fase 2) |
| :--- | :---: | :--- | :--- | :--- |
| **U5** | **P2** | `Theme.kt` (`02`, `05`, `07`, `09`) | **Inconsistência cromática:** `LightColorScheme` não define `primaryContainer`, `secondaryContainer` nem `surfaceVariant`, fazendo o Material 3 cair no **roxo/lilás padrão** em cards de destaque (`Total Geral`, `Por Forma de Pagamento`, FAB `+`, pill selecionada da BottomBar), brigando com a identidade terrosa/bege da ONG. | Definir paleta completa em `Color.kt` / `Theme.kt` (`primaryContainer`, `onPrimaryContainer`, `secondaryContainer`, `surfaceVariant`, `onSurfaceVariant`) em tons terrosos/creme harmônicos. |
| **U6** | **P2** | `LoginScreen.kt` (`01-login.png`) | Teclado virtual cobre o botão `"Entrar"` e não há `ImeAction.Next` (Usuário) nem `ImeAction.Done` (Senha) acionando o login — usuário precisa fechar o teclado manualmente antes de clicar. | Adicionar `imePadding()` + `verticalScroll` + `KeyboardOptions(imeAction = Next/Done)` + `KeyboardActions(onDone = { login() })`. |
| **U7** | **P2** | `CaixaDashboardScreen.kt` (`05-caixa-dashboard.png`) | Na linha de 3 cards (`Bazar`, `Vendas Avulsas`, `Doações`), `"Vendas Avulsas"` quebra em 2 linhas deixando o card do meio **73px mais alto** que os vizinhos. | Usar `IntrinsicSize.Min` + `fillMaxHeight()` na `Row` (ou rótulo curto `"Avulsas"` / `maxLines = 1`). |
| **U8** | **P2** | `GestanteListScreen.kt` (`07-ong-gestantes.png`) | Exibe data ISO crua (`Parto: 2026-12-15`), sem telefone/contato e sem contador de kits recebidos. | Formatar data para `dd/MM/yyyy`, exibir contato e criar tela de detalhe/histórico de kits da gestante. |
| **U9** | **P2** | `HomeScreen.kt` & `KitListScreen.kt` | Pluralização incorreta: `"1 itens com estoque crítico"` e `"1 itens"` (em vez de `"1 item"`). | Criar helper simples de pluralização (`if (count == 1) "1 item" else "$count itens"`). |
| **U10** | **P2** | `build.gradle.kts` (`dev` flavor) | `BASE_URL` do flavor `dev` está fixo em `10.0.2.2:8080` (exclusivo de emulador), impedindo testar `devDebug` em celular físico via `adb reverse tcp:8080 tcp:8080`. | Criar flavor `usb` (ou propriedade Gradle `-PBASE_URL=http://localhost:8080/` + Keycloak `localhost:8081`) para homologação real via USB. |

---

## 3. Evidências Capturadas no Galaxy S24+

| Tela | Captura | Status Visual |
| :--- | :--- | :--- |
| Login | ![Login](./evidencias/01-login.png) | Tema bege OK; teclado cobre botão (`U6`) |
| Seleção de Módulo | ![Seleção](./evidencias/02-selecao-modulo.png) | 3 módulos OK; cards lilás M3 default (`U5`) |
| Comercial Home | ![Home](./evidencias/03-comercial-home.png) | Ações e alertas OK; `"Nova Doação"` (`U4`), `"1 itens"` (`U9`) |
| Bazar e Eventos | ![Bazar](./evidencias/04-bazar-eventos.png) | Chips `AGENDADO` (`InfoBlue`) e `OCORRENDO` 100% legíveis |
| Caixa Dashboard | ![Caixa](./evidencias/05-caixa-dashboard.png) | **Resolvido na Onda 2.1 (`U5`/`U7`):** 3 cards nivelados em `220px` e paleta terrosa/azul aplicada |
| ONG — Doações | ![Doações](./evidencias/06-ong-doacoes.png) | **Resolvido na Onda 2.2:** filtros rápidos (`FilterChip`) por categoria, gênero e tamanho + limpar filtros |
| ONG — Gestantes | ![Gestantes](./evidencias/07-ong-gestantes.png) ![Gestante Detalhe](./evidencias/11-ong-gestante-detalhe.png) | **Resolvido na Onda 2.2 (`U8`):** data `dd/MM/yyyy`, `DatePickerDialog`, contato, badge e Histórico de Kits |
| ONG — Kits | ![Kits](./evidencias/08-ong-kits.png) | `"1 item"` (`U9` corrigido) |
| ONG — Detalhe do Kit | ![Kit Detail](./evidencias/09-ong-kit-detail.png) | **Resolvido na Onda 2.1 (`U1`):** `+ Adicionar` (`487x131px`) e `Entregar Kit` (`488x131px`) visíveis lado a lado |
| ONG — Adicionar Item ao Kit | ![Adicionar Item](./evidencias/10-ong-kit-adicionar-item.png) | **Resolvido na Onda 2.1 (`U2`):** seletor pesquisável de `ItemDoacao` com categoria, tamanho, gênero, estoque (`Disp:`) e validação de quantidade máxima |

---

## 4. Acompanhamento — Onda 2.1 (Homologação Dupla: `mockDebug` + `usbDebug` Real)

**Data:** 25/12/2026 — Galaxy S24+ (`RQCY205QYWB`)

### 4.1 Itens Resolvidos na Onda 2.1 (`mockDebug` validado no S24+)
* ✅ **U1 (`KitDetailScreen`):** `+ Adicionar` e `Entregar Kit` com `weight(1f)` + confirmação antes de entregar + ocultação de `Excluir Kit` quando `ENTREGUE`.
* ✅ **U2 (`AdicionarItemDialog`):** seletor pesquisável de `ItemDoacao` com estoque > 0 substituindo campo numérico de ID.
* ✅ **U3 (`BackHandler`):** `BACK` na tela raiz do módulo (quando `previousBackStackEntry == null`) retorna para `ModuleSelectionScreen` em vez de fechar o app.
* ✅ **U4 (`HomeScreen`):** verificado que `"Nova Doação"` já navega para `${Screen.Caixa.route}?openDoacao=true` (Doação Financeira).
* ✅ **U5 (`Theme.kt` / `Color.kt`):** paleta terrosa/creme completa (`primaryContainer`, `secondaryContainer`, `surfaceVariant`, `onSurfaceVariant`) eliminando o lilás padrão do Material 3.
* ✅ **U6 (`LoginScreen`):** `imePadding()` + `verticalScroll` + `ImeAction.Next`/`Done` acionando login sem fechar o teclado manualmente.
* ✅ **U7 (`CaixaDashboardScreen`):** linha de 3 cards (`Bazar`, `Avulsas`, `Doações`) nivelada em `220px` com `IntrinsicSize.Min` + `fillMaxHeight()`.
* ✅ **U9 (`HomeScreen` / `KitListScreen`):** pluralização corrigida (`"1 item"`).
* ✅ **U10 (`build.gradle.kts`):** novo flavor **`usb`** (`BASE_URL=http://localhost:8080/`, `KEYCLOAK_URL=http://localhost:8081`) e `KEYCLOAK_URL` externalizado em `AuthService`/`AuthInterceptor`.
* ✅ **U8 (`GestanteListScreen` + `GestanteFormScreen`):** resolvido na **Onda 2.2** (data `dd/MM/yyyy`, `DatePickerDialog` em UTC sem off-by-one, contato, badge de kits e Histórico de Kits clicável).
* ✅ **Filtros em Doações (`DoacaoListagemScreen`) e Erro Amigável Admin (`AdminUserListViewModel`):** resolvidos na **Onda 2.2** (`HttpException` 500/502/503/504/403/401 + `IOException` + retry).

### 4.2 Validação E2E Real (`usbDebug` + `adb reverse` + Keycloak 26 + Backend 3.4 + Oracle 26ai)
* ✅ **Login OAuth2 real no Keycloak (`mamae-contente`)** via `adb reverse tcp:8081` funcionando no S24+.
* ✅ **Comercial (Home + Caixa Dashboard)** carregando dados reais do Oracle (`Total Geral R$ 203,01`, `Bazar R$ 51,00`, `Avulsas R$ 151,01`, `Doações R$ 1,00`) e paginação real Spring Boot 3.4 `VIA_DTO` (`fetchAllPages`) sem erros.
* ✅ **ONG (Doações, Gestantes e Kits)** carregando itens reais do Oracle (`OI — rOUPAS / Médio / Qtd 1`) e estados vazios limpos.
* ✅ **Achado Real I1 (corrigido na Onda 2.1):** Keycloak 26 retorna `"Invalid user credentials"` (sem `"or"`), que escapava do tradutor de `AuthService.parseError` — agora mapeado para `"Usuário ou senha inválidos."`.
* 📝 **Achado Real I2 (backlog infra/admin):** tela **Administração → Voluntários** exibiu `"HTTP 500 "` quando o backend local sobe sem `KEYCLOAK_CLIENT_SECRET` configurado no ambiente (melhorar mensagem amigável e erro `503/502` no backend na Onda 2.2/2.3).
* 📝 **Achado Real I3 (backlog infra):** `/actuator/health` exige autenticação (`401`) no `SecurityConfig` atual; avaliar `permitAll()` para healthchecks automatizados.
