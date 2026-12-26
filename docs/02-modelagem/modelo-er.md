# Modelo Entidade-Relacionamento (DER / MER) — Projeto Mamãe Contente

> **SGBD:** Oracle Free 23c (`FREEPDB1`)  
> **Fonte da verdade:** Migrations Flyway [`V1`–`V9`](../../backend/src/main/resources/db/migration/)  
> **Autenticação & Usuários:** Gerenciados externamente pelo **Keycloak 26** (realm `mamae-contente`, roles `ADMIN`, `COMERCIAL_*`, `ONG_*`). Não há tabela `usuario` no Oracle da aplicação.

```mermaid
erDiagram
    ARTESANATO {
        NUMBER id PK
        VARCHAR2 nome "NOT NULL"
        VARCHAR2 descricao
        NUMBER preco "NOT NULL"
        NUMBER quantidade "NULLABLE"
        VARCHAR2 url_imagem
    }

    EVENTO_BAZAR {
        NUMBER id PK
        VARCHAR2 nome "NOT NULL"
        TIMESTAMP data_inicio "NOT NULL"
        TIMESTAMP data_fim "NULLABLE"
        VARCHAR2 local
        VARCHAR2 status "AGENDADO | OCORRENDO | FINALIZADO"
    }

    VENDA {
        NUMBER id PK
        NUMBER evento_id FK "NULLABLE (venda avulsa)"
        TIMESTAMP data_hora "NOT NULL"
        NUMBER valor_total "NOT NULL"
        VARCHAR2 forma_pagamento "PIX | DINHEIRO | DEBITO | CREDITO"
        VARCHAR2 nome_cliente
        VARCHAR2 status_pagamento "PAGO | PENDENTE"
        NUMBER valor_pago
        VARCHAR2 client_request_id UK "NULLABLE (UUID idempotência offline - V8)"
        TIMESTAMP data_venda_cliente "NULLABLE (horário offline no PDV - V8)"
    }

    ITEM_VENDA {
        NUMBER id PK
        NUMBER venda_id FK "NOT NULL"
        NUMBER produto_artesanato_id FK "NOT NULL"
        NUMBER quantidade_vendida "NOT NULL"
        NUMBER preco_praticado "NOT NULL"
    }

    DOACAO_FINANCEIRA {
        NUMBER id PK
        NUMBER valor "NOT NULL"
        VARCHAR2 forma_pagamento "PIX | DINHEIRO | DEBITO | CREDITO"
        TIMESTAMP data_hora "NOT NULL"
        VARCHAR2 nome_doador
        NUMBER evento_id FK "NULLABLE"
    }

    ITEM_DOACAO {
        NUMBER id PK
        VARCHAR2 nome "NOT NULL"
        VARCHAR2 categoria "NOT NULL"
        VARCHAR2 tamanho "RN | P | M | G | ANO_1 | NAO_SE_APLICA"
        CHAR genero "CHAR(1): M | F | U"
        NUMBER quantidade_estoque "DEFAULT 0 NOT NULL"
        VARCHAR2 url_imagem
    }

    GESTANTE {
        NUMBER id PK
        VARCHAR2 nome "NOT NULL"
        VARCHAR2 endereco
        VARCHAR2 contato
        DATE data_prevista_parto "NOT NULL"
        DATE data_cadastro "DEFAULT SYSDATE"
        VARCHAR2 observacoes
    }

    KIT {
        NUMBER id PK
        NUMBER gestante_id FK "NOT NULL"
        VARCHAR2 nome_bebe
        DATE data_nascimento
        VARCHAR2 status "MONTAGEM | ENTREGUE"
        TIMESTAMP data_criacao "DEFAULT CURRENT_TIMESTAMP"
        TIMESTAMP data_entrega "NULLABLE"
    }

    KIT_ITEM {
        NUMBER id PK
        NUMBER kit_id FK "NOT NULL (ON DELETE CASCADE)"
        NUMBER item_doacao_id FK "NOT NULL"
        NUMBER quantidade "NOT NULL"
    }

    REVINFO {
        NUMBER rev PK "IDENTITY (Envers - V9)"
        NUMBER revtstmp "NOT NULL (epoch ms)"
        VARCHAR2 actor_username
        VARCHAR2 actor_name
        VARCHAR2 actor_sub
    }

    ADMIN_AUDIT_EVENT {
        NUMBER id PK "IDENTITY (V9)"
        TIMESTAMP occurred_at "NOT NULL"
        VARCHAR2 actor_username "NOT NULL"
        VARCHAR2 actor_name
        VARCHAR2 actor_sub
        VARCHAR2 action "CRIOU | EDITOU | EXCLUIU | REVOGOU_SESSAO | ALTEROU_PERFIL"
        VARCHAR2 target_entity "USUARIO | PERFIL | SESSAO"
        VARCHAR2 target_id
        VARCHAR2 target_label "NOT NULL"
        VARCHAR2 details
    }

    EVENTO_BAZAR ||--o{ VENDA : "agrupa (opcional)"
    EVENTO_BAZAR ||--o{ DOACAO_FINANCEIRA : "arrecada (opcional)"
    VENDA ||--|{ ITEM_VENDA : "contem"
    ARTESANATO ||--o{ ITEM_VENDA : "vendido em"
    GESTANTE ||--o{ KIT : "recebe"
    KIT ||--o{ KIT_ITEM : "composto por"
    ITEM_DOACAO ||--o{ KIT_ITEM : "alocado em"
```

## Resumo das Migrations Flyway

| Versão | Descrição |
| :--- | :--- |
| `V1` | Cria tabela `artesanato` |
| `V2` | Cria tabela `item_doacao` |
| `V3` | Renomeia `url_foto` para `url_imagem` em `item_doacao` |
| `V4` | Cria tabelas `evento_bazar`, `venda` e `item_venda` |
| `V5` | Adiciona `nome_cliente` e `status_pagamento` em `venda` (suporte a Fiado) |
| `V6` | Torna `venda.evento_id` nullable, adiciona `valor_pago` e cria `doacao_financeira` |
| `V7` | Cria tabelas `gestante`, `kit` e `kit_item` |
| `V8` | Adiciona `client_request_id` (`UNIQUE`) e `data_venda_cliente` em `venda` (idempotência e PDV offline) |
| `V9` | Cria `revinfo`, 9 tabelas de auditoria Hibernate Envers (`*_aud` para todas as entidades de negócio) e `admin_audit_event` para eventos administrativos/Keycloak |
