# Protótipos de Alta Fidelidade (UI/UX)

**Ferramenta:** Figma  
**Status Atual:** Aprovado para Desenvolvimento (**v2.0 — Design System Warm & 30 Telas**)

## Acesso ao Projeto Oficial (v2.0)

Para inspecionar variáveis de cor, espaçamentos, tipografia `Roboto`, componentes reutilizáveis e todas as 30 telas em alta fidelidade, acesse o arquivo oficial:

**[Abrir Projeto Mamãe Contente v2.0 no Figma](https://www.figma.com/design/JJYs7oZMcf5kfhkLT53okj)**

---

## Design System (Material 3 Warm)

Os tokens do arquivo no Figma estão sincronizados com `mobile/app/src/main/java/com/projeto/mamaecontente/ui/theme/Color.kt` e `Theme.kt`, expandidos com tokens semânticos quentes para alertas e governança:

| Token | Hex | Uso Principal |
| :--- | :---: | :--- |
| `brand/brown-primary` | `#5D4037` | TopAppBar, CTAs primários, bordas ativas |
| `brand/brown-light` | `#8D6E63` | Ações secundárias e ícones de apoio |
| `surface/background-beige` | `#FFF3E0` | Fundo padrão das telas |
| `surface/card-background` | `#FFE0B2` | KPIs secundários e destaques |
| `surface/primary-container` | `#EBD3B8` | Cards principais, pílula ativa da BottomBar |
| `surface/secondary-container` | `#F3DFC1` | BottomNavBar e steppers |
| `semantic/success-green` / `container` | `#2E7D32` / `#E8F5E9` | Online, Pago, Entregue, Desconto aplicado |
| `semantic/warning-amber` / `container` | `#B26A00` / `#FFF4E0` | Modo Offline, Fiados, Estoque Baixo, Alertas Admin |
| `semantic/error-terracotta` / `container` | `#B3261E` / `#FDECEA` | Conflitos de Sync, Esgotado, Encerrar Sessão |
| `semantic/info-blue` / `container` | `#1565C0` / `#E3EEF8` | Fila Outbox, Em Montagem, Avisos de Governança |

---

## Snapshots da Versão 2.0 (Fases 4 & 5)

O arquivo está organizado em **3 páginas** no Figma cobrindo 100% dos fluxos do aplicativo:

### Página 1 — `00 — Design System & Admin` (6 telas + Design System)
* **Telas:** Painel Admin (KPIs + Alertas + Atividade Recente), Voluntários & Sessões (`Online/Offline`, último login e revogação), Perfis de Acesso (4 presets amigáveis em PT-BR), Auditoria de Dados (`_aud` timeline com diff), Cadastro de Voluntário e Modal de Confirmação de Encerramento de Sessão.

![Módulo Administrativo — 4 Telas Principais](./v2.0/01-modulo-admin-telas.png)

![Módulo Administrativo — Cadastro de Voluntário e Modal de Sessão](./v2.0/02-modulo-admin-cadastro-modal.png)

### Página 2 — `01 — Acesso, Comercial & PDV` (13 telas)
* **Acesso & Home:** Login, Seleção de Módulo personalizada, Home Comercial Online e Home Comercial Offline (com alerta de fila Outbox e CTA de Bazares Offline).
* **Bazar, PDV & Estoque:** Eventos de Bazar, PDV Offline, Vendas Pendentes (Outbox + resolução de conflito), Estoque de Artesanatos, **PDV Online**, **BottomSheet do Carrinho com edição de preço/desconto**, **Modal de Finalização (Nome do Cliente + Pagamento + Fiado)**, Cadastro de Artesanato e Cadastro de Bazar.

![Acesso e Início Comercial](./v2.0/03-acesso-home-comercial.png)

![Bazar, PDV Offline, Vendas Pendentes e Estoque](./v2.0/04-bazar-pdv-offline-estoque.png)

![PDV Online, Carrinho com Desconto, Checkout e Cadastros](./v2.0/05-pdv-online-carrinho-checkout-cadastros.png)

### Página 3 — `02 — Caixa & Módulo ONG` (11 telas)
* **Caixa & Financeiro:** Dashboard do Caixa (com `+ Lançar` na `TopAppBar`, eliminando sobreposição de FAB no extrato), Fiados Pendentes, Histórico de Vendas & Receitas e **Modal de Lançamento de Doação Financeira**.
* **Módulo ONG:** Estoque de Doações (com filtros por categoria/gênero/tamanho), Gestantes, Kits Enxoval, Detalhe & Entrega do Kit, Cadastro de Doação (Item), Cadastro de Gestante (`dd/MM/yyyy`) e **Modal de Adicionar Item ao Kit**.

![Caixa, Fiados e Histórico de Vendas](./v2.0/06-caixa-fiados-historico.png)

![Módulo ONG — Doações, Gestantes e Kits](./v2.0/07-modulo-ong-telas.png)

![Lançamento de Doação Financeira, Cadastros e Modal de Kit](./v2.0/08-doacoes-cadastros-modais-ong.png)

### Padrões Derivados (Reutilização Direta)
* **Venda Avulsa:** reutiliza integralmente os componentes do `PDV Online` (`06A` + `06B` + `06C`) sem cabeçalho de evento de bazar.
* **Detalhe da Gestante (Histórico de Kits):** combina o card de resumo da Gestante (`13`) com a lista de cards de Kits (`14`).
* **Empty States & Error States:** seguem o padrão centralizado com ícone da paleta `brand/brown-light`, mensagem clara em PT-BR e botão primário de ação (`Cadastrar` ou `Tentar novamente`).

---

## Histórico — Versão 1.0 (Legado)

Arquivo histórico original da v1.0: [Figma v1.0](https://www.figma.com/design/ByBtmAuWBHcbludPVqS1yL/m%C3%A3e-Contente?node-id=0-1&t=kZrGksSiSuiK7DwZ-1)

### Fluxo de Estoque Artesanato (v1.0)
| Home | Listagem | Cadastro | Edição |
| :---: | :---: | :---: | :---: |
| ![Home](./v1.0/01-home.png) | ![Listagem](./v1.0/02-listagem-artesanato.png) | ![Cadastro](./v1.0/03-cadastro-artesanato.png) | ![Edição](./v1.0/04-editar-artesanato.png) |

### Fluxo do Bazar (v1.0)
| Home | Listagem | Cadastro |
| :---: | :---: | :---: |
| ![Home](./v1.0/01-home.png) | ![Listagem](./v1.0/05-listagem-bazar.png) | ![Cadastro](./v1.0/06-cadastro-bazar.png) |

### Fluxo de Doação (v1.0)
| Home | Listagem | Cadastro | Edição |
| :---: | :---: | :---: | :---: |
| ![Home](./v1.0/01-home.png) | ![Listagem](./v1.0/07-listagem-doacao.png) | ![Cadastro](./v1.0/08-cadastro-doacao.png) | ![Edição](./v1.0/09-editar-doacao.png) |
