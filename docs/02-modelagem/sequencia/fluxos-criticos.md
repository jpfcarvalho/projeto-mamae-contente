# Diagramas de Sequência — Fluxos Críticos

> Mantidos exclusivamente para fluxos complexos de negócio e segurança (conforme `mamae-docs-sync`). CRUDs simples não possuem diagrama de sequência.

---

## 1. Autenticação e Refresh Automático de Token (401)

```mermaid
sequenceDiagram
    actor Usuario
    participant App as Mobile (Retrofit + AuthInterceptor)
    participant KC as Keycloak 26 (mamae-contente)
    participant API as Backend (Spring Boot OAuth2)

    Usuario->>App: Faz login (usuário + senha)
    App->>KC: POST /token (grant_type=password)
    KC-->>App: access_token + refresh_token (roles no JWT)
    App->>App: Salva tokens no EncryptedSharedPreferences

    Usuario->>App: Acessa tela protegida
    App->>API: GET /api/... (Bearer access_token expirado)
    API-->>App: 401 Unauthorized
    App->>KC: POST /token (grant_type=refresh_token)
    alt Refresh válido
        KC-->>App: Novo access_token + refresh_token
        App->>API: Reenvia GET /api/... (Novo Bearer token)
        API-->>App: 200 OK
    else Refresh expirado/inválido
        KC-->>App: 400/401
        App->>Usuario: Limpa sessão e redireciona para Login
    end
```

---

## 2. Venda no PDV, Baixa de Estoque e Reflexo no Caixa / Fiado

```mermaid
sequenceDiagram
    actor Voluntaria
    participant PDV as Mobile (VendaPDVScreen / VendaViewModel)
    participant API as VendaController / VendaServiceImpl
    participant DB as Oracle 23c

    Voluntaria->>PDV: Adiciona artesanatos ao carrinho
    PDV->>PDV: Reserva quantidade localmente e calcula total
    Voluntaria->>PDV: Finaliza venda (FormaPagamento + PAGO ou PENDENTE)
    PDV->>API: POST /api/eventos/{eventoId}/vendas
    API->>DB: Valida evento + baixa estoque de Artesanato
    API->>DB: Persiste Venda e ItemVenda
    API-->>PDV: 200 OK (Venda criada)
    PDV->>PDV: Limpa carrinho e exibe sucesso

    opt Se status == PENDENTE (Fiado)
        Voluntaria->>API: PATCH /api/vendas/{id}/pagamento (PAGO + forma + valorPago)
        API->>DB: Atualiza status_pagamento e valor_pago
        API-->>Voluntaria: Reflete no CaixaConsolidado e Extrato
    end
```

---

## 3. Montagem e Entrega de Kit de Enxoval (Módulo ONG)

```mermaid
sequenceDiagram
    actor Voluntaria as Voluntária ONG
    participant App as Mobile (KitDetailScreen / KitDetailViewModel)
    participant API as KitController / KitServiceImpl
    participant DB as Oracle 23c

    Voluntaria->>App: Cria kit vinculado à Gestante
    App->>API: POST /api/ong/kits?gestanteId={id}
    API->>DB: Cria Kit (status = MONTAGEM)
    API-->>App: 201 Created

    loop Para cada item do enxoval
        Voluntaria->>App: Adiciona ItemDoacao + quantidade
        App->>API: POST /api/ong/kits/{kitId}/itens
        API->>DB: Valida estoque disponível e baixa ItemDoacao
        API->>DB: Insere KitItem
        API-->>App: Kit atualizado
    end

    Voluntaria->>App: Clica em "Entregar Kit"
    App->>API: POST /api/ong/kits/{kitId}/entregar
    alt Kit sem itens
        API-->>App: 400 Bad Request / RegraNegocioException ("Não é possível entregar um kit vazio")
    else Kit com itens
        API->>DB: Atualiza status = ENTREGUE e data_entrega = NOW
        API-->>App: 200 OK (Kit entregue)
    end
```

---

## 4. PDV Offline-First & Sincronização Idempotente (Fase 3)

```mermaid
sequenceDiagram
    actor Voluntaria
    participant App as PDV / BazarRepositoryImpl
    participant Room as Room (Cache + Outbox)
    participant WM as WorkManager (SyncVendasWorker)
    participant API as VendaServiceImpl (Backend)
    participant DB as Oracle (PESSIMISTIC_WRITE + UK)

    Voluntaria->>App: Finaliza venda (sem internet / modo avião)
    App->>App: Gera clientRequestId (UUID) + dataVendaCliente
    App->>API: POST /api/eventos/{eventoId}/vendas ou /api/vendas/avulsas (falha com IOException)
    App->>Room: Transação atômica: insere PendingVenda (PENDENTE) + baixa ArtesanatoCache
    App->>WM: Agenda SyncVendasWorker (NetworkType.CONNECTED + backoff)
    App-->>Voluntaria: "Venda salva offline. Será sincronizada automaticamente."

    Note over WM,API: Internet restabelecida
    WM->>Room: Lê vendas PENDENTE/SINCRONIZANDO sob Mutex
    WM->>API: POST /api/eventos/{eventoId}/vendas ou /api/vendas/avulsas (com clientRequestId + dataVendaCliente)
    API->>DB: Verifica client_request_id UNIQUE (idempotência)
    alt Já sincronizada (retry concorrente)
        API-->>WM: 200 OK (VendaDTO existente, sem duplicar)
        WM->>Room: Remove item do Outbox
    else Evento OCORRENDO ou FINALIZADO com dataVendaCliente <= dataFim e estoque suficiente
        API->>DB: SELECT FOR UPDATE (ordem crescente) + baixa estoque + salva Venda
        API-->>WM: 200 OK
        WM->>Room: Remove item do Outbox
    else Estoque insuficiente ou evento já finalizado após dataFim
        API-->>WM: 409 Conflict (ConflitoNegocioException)
        WM->>Room: Marca status = CONFLITO + mensagem para revisão em PendingVendasScreen
    end
```
