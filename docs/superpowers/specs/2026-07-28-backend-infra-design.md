# Backend Infraestrutura — Design

## 1. Banner Spring Boot

**Problema:** Nenhum `banner.txt` no classpath — Spring Boot exibe o banner padrão no startup.

**Solução:** Criar `backend/src/main/resources/banner.txt` com arte ASCII do nome do projeto "Mamãe Contente".

---

## 2. Token Refresh no Mobile

### Problema
- Keycloak padrão: access token expira em 5 minutos, refresh token em 30 minutos
- App mobile não implementa refresh automático
- `AuthInterceptor` atualmente apenas limpa tokens e emite logout ao receber 401/403
- Usuário é forçado a refazer login a cada 5 minutos

### Solução
Adicionar lógica de refresh automático de token no `AuthInterceptor`, seguindo o padrão de mercado (apps como iFood, Uber, bancos).

### Arquitetura

**Fluxo de requisição com refresh:**

```
Usuário Faz Ação → App Envia Requisição com Token Atual
     ↓
Backend Retorna 401 (Token Expirado)
     ↓
Interceptor Fecha Response Original
     ↓
Interceptor Chaveia Lock (synchronized)
     ↓
Verifica se outro thread já renovou o token
     ├── Sim → Usa token novo, retenta requisição original
     └── Não → Chama Keycloak token endpoint:
                 POST /realms/mamae-contente/protocol/openid-connect/token
                 grant_type=refresh_token&refresh_token=xxx
                 ↓
            Sucesso → Salva novo access_token + refresh_token
                    → Retenta requisição original com novo token
                 ↓
            Falha → Limpa tokens, emite logout
```

**Fluxo de refresh concorrente:**
- Usa `synchronized` no interceptor para evitar múltiplos refreh simultâneos
- Após adquirir o lock, verifica se o token já foi atualizado (comparando com o token anterior)
- Se sim, apenas retenta com o novo token sem fazer outro refresh

### Componentes modificados

| Arquivo | Mudança |
|---------|---------|
| `mobile/.../network/AuthInterceptor.kt` | Adicionar refresh logic + synchronized lock |
| `mobile/.../auth/AuthManager.kt` | Adicionar `updateTokens()` para atualizar apenas tokens sem alterar expires_at |

### Observações
- O refresh usa uma chamada OkHttp síncrona direta (não Retrofit) dentro do interceptor
- O interceptor mantém-se como classe sem injeção de dependências (segue o padrão atual)
- Em caso de 403 (não 401), não tenta refresh — apenas limpa tokens (acesso negado)
- Thread-safety garantida via `synchronized` + verificação de token trocado