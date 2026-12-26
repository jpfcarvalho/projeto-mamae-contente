# Manual de Usabilidade — Projeto Mamãe Contente

> **Guia vivo para voluntárias e administradores da ONG Mamãe Contente.**  
> Atualizado continuamente a cada entrega de interface (`mamae-mobile-qa-usability`).

---

## 1. Acesso ao Aplicativo

1. Abra o aplicativo **Mamãe Contente** no celular Android.
2. Informe seu **Usuário** e **Senha** fornecidos pela administração da ONG e toque em **Entrar**.
3. Caso seu usuário tenha acesso a mais de uma área, escolha o módulo desejado na tela **Seleção de Módulo**:
   * **Comercial:** Artesanatos, Bazares, PDV, Vendas Avulsas, Fiado, Caixa e Doações Financeiras.
   * **ONG:** Estoque de Itens de Doação, Cadastro de Gestantes e Montagem/Entrega de Kits de Enxoval.
   * **Administração:** Cadastro de Usuários e Gestão de Permissões.

---

## 2. Módulo Comercial

### Artesanatos
* **Listar e Buscar:** use a barra de busca no topo para filtrar pelo nome do produto; arraste a tela para baixo (*pull-to-refresh*) para atualizar o estoque.
* **Cadastrar / Editar:** toque no botão **+** para adicionar um novo artesanato com nome, descrição, preço (não negativo), quantidade em estoque e foto.

### Bazar e Eventos + PDV
* **Status do Evento:**
  * `AGENDADO` (azul): evento programado; toque em iniciar quando o bazar começar.
  * `OCORRENDO` (marrom principal): bazar ativo; toque no botão do carrinho para abrir o **PDV**.
  * `FINALIZADO` (cinza escuro): evento encerrado; o ícone de histórico permite consultar todas as vendas realizadas.
* **Venda no PDV / Venda Avulsa:**
  1. Selecione os artesanatos e ajuste a quantidade no carrinho (o app impede vender acima do estoque disponível).
  2. Escolha a **Forma de Pagamento** (`PIX`, `Dinheiro`, `Débito`, `Crédito`) e informe se foi **PAGO** ou **PENDENTE (Fiado)**.
  3. Toque em **Finalizar Venda**.

### Caixa, Fiado e Doações Financeiras
* **Dashboard do Caixa:** exibe o consolidado arrecadado, lista de **Fiados pendentes** (com botão de quitação) e **Extrato** de movimentações.
* **Doações Financeiras:** registre doações em dinheiro/PIX e acompanhe a listagem com busca e *pull-to-refresh*.

### Modo Offline e Vendas Pendentes (PDV sem Internet)
* **Vender sem internet (Avulsa e Bazar):** mesmo sem sinal ou em Modo Avião, o app usa o catálogo de artesanatos e a lista de bazares salvos no aparelho (acessíveis pelos atalhos **Venda Rápida (Offline)** e **Bazares (PDV Offline)** na tela inicial offline) para registrar vendas normalmente e exibe o aviso *"Venda salva offline. Será sincronizada automaticamente."*
* **Sincronização automática e manual instantânea:** assim que a internet voltar, o app envia as vendas pendentes em segundo plano sem risco de duplicar vendas ou baixar estoque duas vezes; o botão **Sincronizar agora** executa o envio imediatamente.
* **Tela Vendas Pendentes:** acessível pelo alerta na tela **Início** (ou na tela offline). Exibe vendas `PENDENTE`, `SINCRONIZANDO` ou `CONFLITO` (ex.: se o último item foi vendido por outro caixa), com botões **Sincronizar agora**, **Reenviar** e **Descartar**.

---

## 3. Módulo ONG

* **Itens de Doação:** controle de roupas e itens recebidos com busca por nome/categoria e **filtros rápidos por categoria, gênero e tamanho** (`RN`, `P`, `M`, `G`, `1 Ano (ANO_1)`).
* **Gestantes:** cadastre e acompanhe gestantes beneficiárias com data prevista do parto em formato brasileiro (`dd/MM/aaaa`) via **seletor de calendário**, telefone de contato, badge de kits na listagem e **Histórico de Kits** clicável no detalhe da gestante.
* **Kits de Enxoval:**
  1. Crie um kit vinculado a uma gestante (status inicial `MONTAGEM`).
  2. Toque em **+ Adicionar** para buscar e selecionar itens diretamente do estoque de doações (com visualização de categoria, tamanho, gênero e saldo disponível) — o estoque é baixado automaticamente.
  3. Ao entregar o kit à mãe, toque em **Entregar Kit** e confirme no diálogo de segurança (o app bloqueia a entrega de kits vazios e oculta a exclusão após entregue).

---

## 4. Módulo Administração (v2.0 — Governança & Auditoria)

* **Resumo (Painel Admin):** exibe indicadores em tempo real (*Voluntárias ativas*, *Online agora* e *Ações hoje*), alertas de contas inativas há 60+ dias e prévia da atividade recente (`_aud`).
* **Voluntários & Sessões:** busca, filtros (`Todos`, `Online`, `Inativos`), status `• Online`/`• Offline`, último login, perfil atribuído, edição de acesso e botão **Encerrar sessão** (desconecta imediatamente no Keycloak e registra evento na auditoria).
* **Perfis de Acesso:** 4 perfis prontos em linguagem simples (*Administradora*, *Coordenação Comercial*, *Caixa / PDV* e *Voluntária ONG*) com contador de usuárias e resumo claro das permissões incluídas e bloqueadas.
* **Auditoria de Dados (`_aud`):** linha do tempo pesquisável e filtrável por módulo (`Todos`, `Vendas`, `Estoque`, `ONG`, `Admin`) mostrando quem alterou, quando, qual ação (`CRIOU`, `EDITOU`, `EXCLUIU`, `REVOGOU`) e o resumo *Antes > Depois*.

---

## 5. Boas Práticas de Usabilidade Verificadas (Acessibilidade)
* Alvos de toque ≥ `48dp` em controles interativos (checkboxes, botões de ação e itens de lista).
* Contraste validado no tema Material 3 da ONG (`InfoBlue`, `BrownPrimary`, `onSurfaceVariant`, `error`).
* Feedback claro em português para carregamento, listas vazias e mensagens de erro.

---

## 6. Evidências de Homologação Local (Galaxy S24+ Real via USB — `mockDebug`)

* **Relatório completo de Usabilidade & Fluidez (Fase 1):** [`relatorio-homologacao-fase1.md`](./relatorio-homologacao-fase1.md)
* **Login (tema Material 3 bege aplicado):** ![Login](./evidencias/01-login.png)
* **Seleção de Módulo (Comercial, ONG e Administração):** ![Seleção de Módulo](./evidencias/02-selecao-modulo.png)
* **Comercial — Início (Ações Rápidas, Alertas e Resumo):** ![Comercial Home](./evidencias/03-comercial-home.png)
* **Comercial — Bazar e Eventos (Chips `AGENDADO` e `OCORRENDO`):** ![Bazar e Eventos](./evidencias/04-bazar-eventos.png)
* **Comercial — Dashboard do Caixa (`R$ 1.250,00`, Formas de Pagamento, Fiado e Extrato):** ![Caixa Dashboard](./evidencias/05-caixa-dashboard.png)
* **ONG — Estoque de Doações (com filtros por categoria, gênero e tamanho):** ![ONG Doações](./evidencias/06-ong-doacoes.png)
* **ONG — Gestantes (data `dd/MM/yyyy`, contato, badge e Histórico de Kits):** ![ONG Gestantes](./evidencias/07-ong-gestantes.png) ![ONG Gestante Detalhe](./evidencias/11-ong-gestante-detalhe.png)
* **ONG — Kits, Detalhe do Kit e Seletor de Itens:** ![ONG Kits](./evidencias/08-ong-kits.png) ![ONG Kit Detail](./evidencias/09-ong-kit-detail.png) ![ONG Adicionar Item](./evidencias/10-ong-kit-adicionar-item.png)
* **Homologação Real via USB (`usbDebug`):** validada com `adb reverse tcp:8080/8081` + Keycloak 26 + Backend Spring Boot 3.4 + Oracle 26ai.
* **PDV Offline-First & Sincronização Automática (Galaxy S24+ real com Backend desligado → reconexão no Oracle 26ai):**
  * Home Offline: ![Home Offline](./evidencias/12-home-offline.png)
  * Fila de Vendas Pendentes (`Room` Outbox + `WorkManager`): ![Vendas Pendentes](./evidencias/13-vendas-pendentes.png)
  * Fila sincronizada automaticamente no Oracle (`client_request_id` + `FOR UPDATE`): ![Vendas Sincronizadas](./evidencias/14-vendas-sincronizadas.png)
* **Fluxo E2E automatizado (Maestro):** [`mobile/.maestro/smoke-mock-flow.yaml`](../../mobile/.maestro/smoke-mock-flow.yaml)

---

## 7. Evidências v2.0 — Paridade Completa, PDV/Carrinho & Homologação E2E Real (Galaxy S24+)

* **Ambiente validado (Fase 6 — Onda 6.3):** `app-usb-debug.apk` no **Galaxy S24+ físico via USB** via `adb reverse tcp:8080/8081` contra **Backend Spring Boot 3.4 + Oracle local (`Flyway V9` Envers `_aud`) + Keycloak 26 (`eventsEnabled=true`, `view-events`)**, complementado por auditoria visual completa no emulador `Pixel 8 Pro API 35` (`mockDebug`).
* **Login v2.0 (logo oficial circular) & Seleção de Módulo:** ![Login v2.0](./evidencias/15-v2-login.png) ![Seleção de Módulo v2.0](./evidencias/16-v2-selecao-modulo.png)
* **Home Comercial v2.0 (com `NetworkMonitor` auto-refresh) & Caixa Dashboard v2.0 (aba `Caixa` destacada na barra inferior):** ![Home v2.0](./evidencias/21-v2-home-comercial.png) ![Caixa v2.0](./evidencias/22-v2-caixa-dashboard.png)
* **Comercial v2.0 — Fiados, Estoque e Bazares (cards brancos + chips de filtro `WarmFilterChip`):** ![Fiados v2.0](./evidencias/23-v2-fiados.png) ![Estoque v2.0](./evidencias/24-v2-estoque.png) ![Bazares v2.0](./evidencias/25-v2-bazares.png)
* **PDV v2.0 — Carrinho com Desconto Unitário (`R$ 10,00 -> R$ 8,00`) & Checkout em BottomSheet (Cliente + Fiado + Chips de Pagamento):** ![PDV Carrinho com Desconto](./evidencias/29-v2-pdv-carrinho-desconto.png) ![PDV Checkout v2.0](./evidencias/30-v2-pdv-checkout.png)
* **ONG v2.0 — Doações, Gestantes e Kits Enxoval (chips de filtro, cards brancos e `StatusPill`):** ![ONG Doações v2.0](./evidencias/26-v2-ong-doacoes.png) ![ONG Gestantes v2.0](./evidencias/27-v2-ong-gestantes.png) ![ONG Kits v2.0](./evidencias/28-v2-ong-kits.png)
* **Novo Módulo Administrativo Real (Keycloak 26 + Oracle `V9` Hibernate Envers `_aud` ao vivo após venda #59 com desconto):**
  * Painel Admin (`3 Voluntárias | 1 Online agora | 1 Ações hoje`): ![Painel Admin](./evidencias/17-v2-admin-painel.png)
  * Voluntários & Sessões (`Último login` real do Keycloak + `Encerrar sessão`): ![Voluntários & Sessões](./evidencias/18-v2-admin-voluntarios.png)
  * Perfis de Acesso (Presets calculados em tempo real): ![Perfis de Acesso](./evidencias/19-v2-admin-perfis.png)
  * Auditoria de Dados (`_aud` gravando `Venda #59` + `Artesanato: teste` no Oracle): ![Auditoria de Dados](./evidencias/20-v2-admin-auditoria.png)

### Paridade Fiel ao Figma v2.0 (PR #23 — Refinamento Visual e Correção de Navegação)

Após homologação física no Galaxy S24+, foram alinhados todos os modais, listagens e formulários restantes para fidelidade 100% ao Figma v2.0 e validados em emulador (`Pixel_8_Pro_API_35`, `mockDebug`):

* **Caixa & Financeiro:**
  * Corrigido bug de navegação ao retornar de subtelas (ex.: `Doações Financeiras` → seta voltar) que reabria o modal de doação (`rememberSaveable` para consumo único do `openDoacao`).
  * `Nova Doação Financeira` convertido para `ModalBottomSheet` com chips de forma de pagamento e inputs brancos.
  * Listagens de **Estoque** (`ArtesanatoListagem`), **Bazares**, **Fiados**, **Doações Financeiras** e **Vendas** padronizadas com `WarmFilterChip` marrom escuro ativo + contadores dinâmicos e cards compactos v2.0.
  * Formulários de **Novo Artesanato** (com dropzone creme de foto) e **Novo Bazar** atualizados para layout limpo com barra inferior fixa (`WarmBottomActionBar`).
* **Módulo ONG:**
  * **Nova Doação** com grupos de chips clicáveis para Categoria, Gênero e Tamanho.
  * **Gestantes** e **Kits de Enxoval** com cards ricos (DPP + status formatado de kits, gestante, contagem de itens e data de entrega) e formulários limpos v2.0.
  * **Detalhes do Kit** com resumo em card creme, barra inferior fixa (`+ Adicionar Item` / `✓ Entregar Kit`) e `ModalBottomSheet` de adição de item com busca, seleção única e stepper de quantidade.
* **Módulo Administrativo:**
  * Confirmação de **Encerrar Sessão** convertida para `ModalBottomSheet` (vindo de baixo) com aviso de registro em Auditoria (`_aud`).
  * **Novo Voluntário** atualizado para layout limpo v2.0 com seleção obrigatória de **Perfil de Acesso (Preset) \*** carregada do catálogo e aplicada automaticamente na criação (com recuperação segura em caso de falha parcial).
* **Evidências de Homologação em Emulador (`Pixel_8_Pro_API_35`, `mockDebug`):**
  * Modal `Nova Doação Financeira` (BottomSheet): ![Modal Doação Caixa](./evidencias/21-v2-caixa-modal-doacao.png)
  * Estoque de Artesanato com `WarmFilterChip` + contadores: ![Estoque Paridade v2.0](./evidencias/22-v2-estoque-paridade.png)
  * Detalhes do Kit Enxoval e BottomSheet de Adição de Item: ![Detalhes do Kit](./evidencias/23-v2-kit-detalhes.png) ![Modal Adicionar Item](./evidencias/24-v2-kit-modal-item.png)
  * Encerrar Sessão (BottomSheet) e Novo Voluntário com Presets: ![Encerrar Sessão](./evidencias/25-v2-admin-logout-sheet.png) ![Novo Voluntário](./evidencias/26-v2-admin-novo-voluntario.png)

### Homologação E2E Real Final & Automação Maestro (Fases 7 e 8 — Onda 8.1)

* **Automação E2E (`mobile/.maestro/`):** 4/4 fluxos validados com `PASS (0)` em emulador (`Pixel_8_Pro_API_35`, `mockDebug`): `smoke-mock-flow.yaml`, `comercial-v2-flow.yaml`, `ong-v2-flow.yaml` e `admin-v2-flow.yaml`.
* **Homologação Real (`usbDebug` em aparelho físico Android):** validada ponta a ponta contra **Oracle Free 23c + Keycloak 26 + Backend Spring Boot 3.4** reais via `adb reverse` (`8080` e `8081`), sem erros de negócio, SQL ou autenticação (observação operacional: configurar `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` e `CLOUDINARY_API_SECRET` reais no ambiente de produção para upload de imagens).
* **Segurança & Qualidade (PR #24 e PR #25):** 100% dos 20 ViewModels cobertos por testes unitários JVM (`84,2%` de linhas no pacote `ui/viewmodel`), seleção explícita de Perfil de Acesso (sem pré-seleção automática de `ADMINISTRADORA`) e limite `MAX_DIGITS = 12` nos campos monetários com `CurrencyVisualTransformation` (preço de artesanato, valor de doação financeira e quitação de fiado).
