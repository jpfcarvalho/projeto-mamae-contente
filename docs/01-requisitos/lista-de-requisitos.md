# Lista de Requisitos — Projeto Mamãe Contente

**Versão:** 2.1  
**Status:** Ativo (Documento Vivo)  
**Última Atualização:** 26/12/2026

## 1. Visão Geral
O **Projeto Mamãe Contente** é um sistema fullstack (Backend Java 21 / Spring Boot 3.4 + Mobile Android Kotlin / Jetpack Compose) destinado à gestão operacional de uma ONG de apoio a gestantes e bebês, dividido em 3 contextos delimitados (**Comercial**, **ONG** e **Administração**).

## 2. Requisitos Funcionais (RF)

| ID | Módulo | Descrição do Requisito | Prioridade | Status |
| :--- | :--- | :--- | :--- | :--- |
| **RF001** | **Autenticação** | Login de voluntários e administradores via Keycloak 26 (OAuth2/JWT) com renovação automática de token (`refresh_token`) e controle de acesso por roles (`ADMIN`, `COMERCIAL_*`, `ONG_*`). | Alta | Implementado |
| **RF002** | **Comercial** | CRUD completo de itens de **Artesanato** (nome, descrição, preço não negativo, quantidade em estoque e imagem no Cloudinary). | Alta | Implementado |
| **RF003** | **Comercial** | Gestão de **Eventos de Bazar** (`AGENDADO`, `OCORRENDO`, `FINALIZADO`) com controle de ciclo de vida e histórico de vendas por evento. | Alta | Implementado |
| **RF004** | **ONG** | CRUD completo de **Itens de Doação** (nome, categoria, tamanho `RN`/`P`/`M`/`G`/`ANO_1`/`NAO_SE_APLICA`, gênero `M`/`F`/`U`, quantidade em estoque e imagem). *Sem valor comercial.* | Alta | Implementado |
| **RF005** | **ONG** | Filtrar o estoque de doações por categoria, tamanho e gênero com busca textual na interface mobile (filtragem client-side sobre as páginas carregadas via `fetchAllPages`). | Média | Implementado |
| **RF006** | **ONG** | CRUD completo de **Gestantes beneficiárias** (nome, endereço, contato, data prevista do parto com seletor `dd/MM/yyyy`, observações) e visualização do histórico de kits recebidos. | Alta | Implementado |
| **RF007** | **ONG** | Criação e gestão de **Kits de Enxoval** vinculados a uma gestante, incluindo dados opcionais do bebê (`nomeBebe`, `dataNascimento`) e status (`MONTAGEM`, `ENTREGUE`). | Alta | Parcial (escrita de `nomeBebe`/`dataNascimento` pendente via API/UI) |
| **RF008** | **ONG** | Adicionar/remover itens de doação em um Kit via seletor pesquisável com saldo visível, validando estoque disponível. | Alta | Implementado |
| **RF009** | **ONG** | Baixa automática de estoque de doações ao alocar itens no Kit, bloqueio de entrega de kit vazio e confirmação explícita de entrega irreversível. | Alta | Implementado |
| **RF010** | **Comercial** | **PDV (Bazar e Venda Avulsa):** carrinho com validação de estoque, edição de preço praticado (não negativo), seleção de forma de pagamento (`PIX`, `DINHEIRO`, `DEBITO`, `CREDITO`) e status (`PAGO`, `PENDENTE`/Fiado). | Alta | Implementado |
| **RF011** | **Comercial** | **Gestão de Fiados:** listagem de vendas pendentes, quitação total ou parcial (`valorPago`) e estorno/exclusão com reposição de estoque. | Alta | Implementado |
| **RF012** | **Comercial** | **Caixa e Doações Financeiras:** registro de doações financeiras, dashboard consolidado (total geral, bazar, vendas avulsas, doações, por forma de pagamento, fiados pendentes) e extrato de movimentações. | Alta | Implementado |
| **RF013** | **Administração** | Gestão de usuários (criar, editar, excluir, redefinir senha) e atribuição granular de permissões por grupo via Keycloak Admin API. | Alta | Implementado |
| **RF014** | **Dashboard** | Telas iniciais com atalhos rápidos e indicadores operacionais (Dashboard Comercial com pendências/alertas de estoque baixo e Painel Administrativo em RF016). | Média | Implementado |
| **RF015** | **Comercial (Offline)** | **PDV Offline-First com Sincronização Automática:** permitir registrar vendas no bazar sem conectividade de rede (persistência local + Outbox), garantindo idempotência (`client_request_id`), controle de concorrência de estoque e sincronização automática ao reconectar sem perda nem duplicação de vendas. | Alta | Implementado |
| **RF016** | **Administração** | **Governança, Presets e Auditoria (`_aud`):** painel administrativo consolidado, gestão de sessões ativas com revogação imediata, catálogo de Perfis de Acesso (Presets) com princípio do menor privilégio e trilha de auditoria automática em banco Oracle via Hibernate Envers (`_aud`) + `ADMIN_AUDIT_EVENT`. | Alta | Implementado |

## 3. Requisitos Não Funcionais (RNF)

| ID | Categoria | Descrição do Requisito | Prioridade |
| :--- | :--- | :--- | :--- |
| **RNF001** | **Usabilidade & Acessibilidade** | Interface móvel em Material 3 com identidade visual terrosa/pastel, alvos de toque ≥ `48dp`, contraste WCAG AA e mensagens claras em português. | Alta |
| **RNF002** | **Desempenho & Paginação** | Todas as listagens de API e Mobile devem suportar paginação real (*infinite scroll* / `PageResponse<T>`), sem truncar registros na página 0. | Alta |
| **RNF003** | **Plataforma Mobile** | Aplicativo Android nativo em **Kotlin** + **Jetpack Compose** + **Hilt** + **Retrofit**, suportando Android 8.0+ (API 26+). | Alta |
| **RNF004** | **Arquitetura Backend** | **Java 21** + **Spring Boot 3.4** estruturado como Monólito Modular, com separação limpa Controller → Service → Repository e validação de contrato DTO. | Alta |
| **RNF005** | **Persistência** | Banco relacional **Oracle Free 23c** (`FREEPDB1`) com versionamento obrigatório via **Flyway** (`V1`–`Vn`). | Alta |
| **RNF006** | **Segurança & RBAC** | Autenticação federada via **Keycloak 26** (OAuth2/JWT), armazenamento seguro de tokens no Mobile (`EncryptedSharedPreferences`) e testes explícitos de RBAC por perfil. | Alta |
| **RNF007** | **Conectividade & Resiliência** | Operação online-first nos módulos administrativos/ONG e **offline-first resiliente no PDV** com fila de sincronização idempotente. | Alta |
| **RNF008** | **Qualidade & CI/CD** | Cobertura de testes automatizados medida via **JaCoCo** no Backend (gate mínimo de linha na pipeline) e no Mobile (relatório automático no CI com gate progressivo) em todo Pull Request. | Alta |

## 4. Glossário do Domínio

* **Comercial (Bazar/PDV):** Setor responsável pela confecção/venda de artesanatos, controle de eventos de bazar, fiados, doações financeiras e caixa para arrecadação de fundos.
* **ONG (Doações/Kits):** Setor responsável pelo estoque gratuito de itens doados, cadastro de gestantes beneficiárias e montagem/entrega de kits de enxoval.
* **Administração:** Gestão de voluntários, senhas e permissões granulares de acesso no Keycloak.
