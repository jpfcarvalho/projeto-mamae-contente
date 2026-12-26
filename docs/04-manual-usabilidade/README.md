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

---

## 3. Módulo ONG

* **Itens de Doação:** controle de roupas e itens recebidos por categoria, tamanho (`RN`, `P`, `M`, `G`, `1 Ano (ANO_1)`, `Não se aplica`) e gênero (`M`, `F`, `U`).
* **Gestantes:** cadastre e acompanhe gestantes beneficiárias (nome, contato, endereço, data prevista do parto e observações).
* **Kits de Enxoval:**
  1. Crie um kit vinculado a uma gestante (status inicial `MONTAGEM`).
  2. Toque em **+ Adicionar** para buscar e selecionar itens diretamente do estoque de doações (com visualização de categoria, tamanho, gênero e saldo disponível) — o estoque é baixado automaticamente.
  3. Ao entregar o kit à mãe, toque em **Entregar Kit** e confirme no diálogo de segurança (o app bloqueia a entrega de kits vazios e oculta a exclusão após entregue).

---

## 4. Módulo Administração

* **Usuários:** crie, edite, exclua ou redefina a senha de voluntárias.
* **Permissões:** toque em qualquer linha de permissão para marcar/desmarcar o acesso da usuária nos módulos **Comercial**, **ONG** e **Administração**, e confirme em **Salvar**.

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
* **ONG — Estoque de Doações:** ![ONG Doações](./evidencias/06-ong-doacoes.png)
* **ONG — Gestantes:** ![ONG Gestantes](./evidencias/07-ong-gestantes.png)
* **ONG — Kits, Detalhe do Kit e Seletor de Itens:** ![ONG Kits](./evidencias/08-ong-kits.png) ![ONG Kit Detail](./evidencias/09-ong-kit-detail.png) ![ONG Adicionar Item](./evidencias/10-ong-kit-adicionar-item.png)
* **Homologação Real via USB (`usbDebug`):** validada com `adb reverse tcp:8080/8081` + Keycloak 26 + Backend Spring Boot 3.4 + Oracle 26ai.
* **Fluxo E2E automatizado (Maestro):** [`mobile/.maestro/smoke-mock-flow.yaml`](../../mobile/.maestro/smoke-mock-flow.yaml)
