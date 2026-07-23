# Arquitetura de Autenticação, RBAC e Módulos

**Data:** 23/07/2026
**Status:** Aprovado
**Última Atualização:** 23/07/2026

## 1. Visão Geral

O sistema será dividido em **3 módulos de negócio** mais um módulo de **autenticação cross-cutting**:

- **Autenticação + RBAC** (cross-cutting): Keycloak + Spring Security OAuth2 Resource Server
- **Módulo Comercial** (existente): Artesanato, Bazar, Vendas, Caixa, Fiados
- **Módulo ONG** (novo + migração): Estoque de Doações, Gestantes, Kits
- **Módulo Administração** (novo): Gestão de voluntários e permissões

Todo o sistema (todos os módulos) fica atrás de autenticação. O usuário faz login, escolhe o módulo desejado e navega dentro dele.

## 2. Infraestrutura

### 2.1 Docker Compose

```yaml
services:
  backend:       # existente — Spring Boot 3.4.2 / Java 21
  oracle-db:     # existente — Oracle Free 23.4
  nginx:         # existente — proxy reverso
  keycloak:      # NOVO
    image: quay.io/keycloak/keycloak:26.0
    ports: ["8081:8080"]
    environment:
      KC_DB: oracle
      KC_DB_URL: jdbc:oracle:thin:@oracle-db:1521/FREEPDB1
      KC_DB_USERNAME: system
      KC_DB_PASSWORD: oracle
      KC_HOSTNAME: localhost
    depends_on:
      oracle-db: { condition: service_healthy }
```

Keycloak utiliza o mesmo Oracle DB (schema próprio).

### 2.2 Backend — Monólito Modular

```
com.projeto.mamaecontente
├── MamaeContenteApplication.java
├── config/
│   ├── SecurityConfig.java           ← OAuth2 Resource Server + CORS
│   └── KeycloakRoleConverter.java    ← extrai roles do JWT
├── auth/                             ← NOVO
├── comercial/                        ← EXISTENTE (renomeado/organizado)
│   ├── artesanato/
│   ├── bazar/
│   ├── venda/
│   └── caixa/
├── ong/                              ← NOVO + ItemDoacao migrado
│   ├── itemdoacao/                   ← migrado do pacote raiz
│   ├── gestante/                     ← NOVO
│   └── kit/                          ← NOVO
├── admin/                            ← NOVO
│   └── ... (UserController, UserService → Keycloak Admin API)
└── shared/
    ├── dto/
    ├── exception/
    └── util/
```

Cada submódulo é independente: controller, service, model, repository próprios.
Submódulos não se importam — comunicação via interfaces em `shared/` se necessário.

## 3. Fluxo de Autenticação

```
[App Mobile] ←→ [Keycloak] ←→ [Backend Spring Boot]
     |              |                  |
     |-- Login ---->|                  |
     |<-- Auth Code -|                  |
     |-- Token Req ->|                  |
     |<-- JWT --------|                  |
     |-- Req + Bearer ------------------>|--> valida JWT via JWKS
     |<-- Resposta ----------------------|
```

- **Mobile:** AppAuth (Authorization Code + PKCE via Chrome Custom Tab)
- **Token storage:** `EncryptedSharedPreferences` no Android
- **Refresh automático:** Interceptor do Retrofit tenta refresh em 401
- **Logout:** limpa token local → volta para LoginScreen
- **Roles no mobile:** O app decodifica o payload do JWT (sem verificar assinatura — só lê o JSON) para extrair as roles e decidir UI condicional
- **Backend:** Spring Security como OAuth2 Resource Server, valida JWT via JWKS endpoint do Keycloak

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakRoleConverter()))
        );
        return http.build();
    }
}
```

Controle de acesso via `@PreAuthorize("hasRole('COMERCIAL')")` nos endpoints.

### 3.1 Bootstrap do Keycloak

Setup inicial feito uma vez (manual ou script):

1. Acessar Keycloak Admin Console em `http://localhost:8081`
2. Criar realm `mamae-contente`
3. Criar client **confidential** `mamae-contente-backend` com Service Account habilitada
   - Atribuir role `realm-management / manage-users` ao Service Account
4. Criar client **public** `mamae-contente-mobile` com Standard Flow + PKCE habilitados
5. Criar todas as Realm Roles listadas na Seção 5
6. Criar usuário admin inicial (master) com role `ADMIN`

## 4. Navegação do Frontend (Mobile)

### 4.1 Estrutura de NavHost

```
AppNavigation.kt (NavHost raiz)
├── LoginScreen          → route: "login"
├── ModuleSelectionScreen → route: "module_selection"
└── ComercialNavigation   → route: "comercial" (NavHost aninhado)
└── OngNavigation         → route: "ong" (NavHost aninhado)
```

O NavHost raiz gerencia apenas login → seleção de módulo. Cada módulo tem seu próprio `NavHost` aninhado com suas próprias rotas e bottom bar. Isso mantém os módulos isolados — o backstack de um não interfere no outro.

### 4.2 Telas

```
LoginScreen
  └── ModuleSelectionScreen
        ├── [Módulo Comercial]       ← se tem role COMERCIAL
        ├── [Módulo ONG]             ← se tem role ONG
        └── [Administração]          ← se tem role ADMIN
              ├── Listagem de Voluntários
              ├── Cadastro/Edição de Voluntário
              └── Gerenciar Permissões (checkboxes de roles)
```

Cada módulo tem **NavHost independente** com sua própria bottom bar:

- **Comercial:** BottomNav: [Início, Estoque, Vendas, Caixa] — telas existentes
- **ONG:** BottomNav: [Estoque Doações, Gestantes, Kits]
- **Admin:** sem bottom bar, navegação por lista

Organização do código:
```
ui/
├── navigation/
│   ├── AppNavigation.kt          ← Login + ModuleSelection
│   ├── ComercialNavigation.kt    ← NavHost do comercial
│   └── OngNavigation.kt          ← NavHost do ONG
├── screens/
│   ├── login/
│   ├── moduleselection/
│   ├── admin/                    ← NOVO
│   ├── comercial/                ← existente
│   └── ong/                      ← doação + novo
│       ├── itemdoacao/           ← migrado
│       ├── gestante/             ← NOVO
│       └── kit/                  ← NOVO
├── components/
│   ├── BottomNavBar.kt           ← adaptado para receber items por módulo
│   └── ...
└── viewmodel/
    ├── ong/                      ← NOVO
    └── ... (comercial existente)
```

Nova rota em Screen.kt:
```kotlin
object ModuleSelection : Screen("module_selection")
```

## 5. Modelo de Permissões (RBAC)

### 5.1 Roles do Realm

#### Acesso a Módulos
| Role | Descrição |
|------|-----------|
| `COMERCIAL` | Acesso ao módulo Comercial |
| `ONG` | Acesso ao módulo ONG |
| `ADMIN` | Acesso total + gestão de usuários |

**Regra:** A role base (`COMERCIAL` / `ONG`) é necessária para acessar o módulo. Com ela, o usuário vê as telas e dados do módulo, mas ações específicas (cadastrar, excluir, etc.) exigem as roles específicas. Sem a role base, o módulo nem aparece no ModuleSelection.

#### Comercial — Ações
| Role | Descrição |
|------|-----------|
| `COMERCIAL_VENDA_EXCLUIR` | Excluir vendas |
| `COMERCIAL_CAIXA_VISUALIZAR` | Visualizar caixa |
| `COMERCIAL_CAIXA_LANCAR` | Lançar doação financeira |
| `COMERCIAL_FIADO_CADASTRAR` | Registrar fiado |
| `COMERCIAL_ARTESANATO_VISUALIZAR` | Ver estoque de artesanato |
| `COMERCIAL_ARTESANATO_CADASTRAR` | Cadastrar/editar artesanato |
| `COMERCIAL_ARTESANATO_EXCLUIR` | Excluir artesanato |
| `COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR` | Excluir doação financeira |
| `COMERCIAL_BAZAR_VISUALIZAR` | Ver listagem de bazares/eventos |
| `COMERCIAL_BAZAR_CADASTRAR` | Criar/editar bazar |
| `COMERCIAL_BAZAR_EXCLUIR` | Excluir bazar |
| `COMERCIAL_PDV_REALIZAR` | Acessar e processar vendas no PDV |
| `COMERCIAL_VENDA_AVULSA_REALIZAR` | Acessar e processar vendas avulsas |
| `COMERCIAL_VENDA_VISUALIZAR` | Ver histórico de vendas (listagem) |

#### ONG — Ações
| Role | Descrição |
|------|-----------|
| `ONG_ITEMDOACAO_CADASTRAR` | Cadastrar/editar itens do estoque de doações |
| `ONG_ITEMDOACAO_EXCLUIR` | Excluir itens do estoque |
| `ONG_GESTANTE_CADASTRAR` | Cadastrar/editar gestantes |
| `ONG_GESTANTE_EXCLUIR` | Excluir gestantes |
| `ONG_KIT_MONTAR` | Montar kits |
| `ONG_KIT_ENTREGAR` | Entregar kit (baixa no estoque) |

### 5.2 Aplicação

**Backend — `@PreAuthorize` por endpoint:**
```java
@GetMapping
@PreAuthorize("hasRole('COMERCIAL_VENDA_VISUALIZAR')")
public List<VendaDTO> listar() { ... }

@DeleteMapping("/{id}")
@PreAuthorize("hasRole('COMERCIAL_VENDA_EXCLUIR')")
public void excluir(@PathVariable Long id) { ... }
```

**Frontend — roles lidas do JWT para UI condicional:**
```kotlin
if (AuthManager.hasRole("COMERCIAL_VENDA_EXCLUIR")) {
    IconButton(onClick = { showDeleteDialog = true }) { ... }
}
```

**ModuleSelection — filtrado por role:**
```kotlin
if (AuthManager.hasRole("COMERCIAL")) {
    Card("Módulo Comercial", onClick = { navController.navigate("comercial") })
}
```

## 6. Módulo ONG — Entidades e Relacionamentos

### 6.1 Entidades

**ItemDoacao** (existente — migrado para pacote `ong/`)
- `id: Long`, `nome: String`, `categoria: String`, `tamanho: Enum`, `genero: Enum`
- `quantidadeEstoque: Integer`, `urlImagem: String`
- Método `baixarEstoque(quantidade)` com validação

**Gestante** (NOVA)
- `id: Long`, `nome: String`, `endereco: String`, `contato: String`
- `dataPrevistaParto: LocalDate`, `dataCadastro: LocalDate`, `observacoes: String`

**Kit** (NOVO)
- `id: Long`, `gestante_id: Long` (FK → Gestante)
- `nomeBebe: String` (opcional), `dataNascimento: LocalDate` (opcional)
- `status: Enum [MONTAGEM, ENTREGUE]`
- `dataCriacao: LocalDateTime`, `dataEntrega: LocalDateTime` (nullable)

**KitItem** (NOVO)
- `id: Long`, `kit_id: Long` (FK → Kit), `itemDoacao_id: Long` (FK → ItemDoacao)
- `quantidade: Integer`

### 6.2 Fluxo do Kit

```
1. Selecionar Gestante → criar Kit (status = MONTAGEM)
2. Adicionar itens via KitItem (valida quantidadeEstoque disponível)
3. Finalizar/Entregar → status = ENTREGUE, dataEntrega = now()
                        → baixarEstoque() em cada ItemDoacao vinculado
```

### 6.3 Migrations Flyway

```sql
CREATE TABLE gestante (
    id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    nome VARCHAR2(100) NOT NULL,
    endereco VARCHAR2(255),
    contato VARCHAR2(50),
    data_prevista_parto DATE NOT NULL,
    data_cadastro DATE DEFAULT SYSDATE,
    observacoes VARCHAR2(500)
);

CREATE TABLE kit (
    id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    gestante_id NUMBER NOT NULL REFERENCES gestante(id),
    nome_bebe VARCHAR2(100),
    data_nascimento DATE,
    status VARCHAR2(20) NOT NULL DEFAULT 'MONTAGEM',
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_entrega TIMESTAMP
);

CREATE TABLE kit_item (
    id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    kit_id NUMBER NOT NULL REFERENCES kit(id) ON DELETE CASCADE,
    item_doacao_id NUMBER NOT NULL REFERENCES item_doacao(id),
    quantidade NUMBER NOT NULL CHECK (quantidade > 0)
);
```

## 7. Módulo Administração — Gestão de Voluntários

### 7.1 Arquitetura

```
[App Mobile]
    ↓ Authorization: Bearer <token>
[Backend /api/admin/*]
    ↓ Service Account (client_credentials)
[Keycloak Admin REST API]
```

- Backend usa Client **confidential** com Service Account
- Service Account tem role `realm-management / manage-users` no Keycloak
- App nunca chama Keycloak diretamente

### 7.2 Endpoints

```
GET    /api/admin/users                            → listar voluntários
POST   /api/admin/users                            → criar voluntário
PUT    /api/admin/users/{id}                       → editar dados
PUT    /api/admin/users/{id}/roles                 → atribuir/remover roles
PUT    /api/admin/users/{id}/reset-password        → redefinir senha
DELETE /api/admin/users/{id}                       → desativar/excluir
```

### 7.3 Telas do Admin (Mobile)

- **Listagem:** nome, email, papéis, ativo/inativo
- **Cadastro:** nome, email, senha inicial
- **Edição:** dados básicos, redefinir senha, ativar/desativar
- **Permissões:** tela com checkboxes agrupadas por módulo (Comercial / ONG / Admin)

## 8. Ordem de Implementação

### Fase 1 — Infraestrutura de Autenticação
1. Adicionar Keycloak ao Docker Compose
2. Configurar SecurityConfig + KeycloakRoleConverter no backend
3. Criar AdminController + integração com Keycloak Admin API
4. Criar LoginScreen no app (AppAuth + PKCE)
5. Criar AuthManager (guardar token, refresh, expirar)
6. Adicionar Interceptor no Retrofit para Bearer token

### Fase 2 — Módulo Administração
7. Criar ModuleSelectionScreen
8. Criar telas de admin: listagem, cadastro, edição, permissões

### Fase 3 — Blindar Módulo Comercial existente
9. Adicionar @PreAuthorize em todos os endpoints do comercial
10. Adicionar verificação de roles no frontend comercial
11. Testar funcionamento com autenticação

### Fase 4 — Novo Módulo ONG
12. Migrar ItemDoacao + controllers/services para pacote ong/
13. Criar entidades Gestante e Kit/KitItem
14. Criar migrations Flyway para novas tabelas
15. Criar CRUD de Gestantes (backend + frontend)
16. Criar CRUD de Kits com montagem e entrega (backend + frontend)
17. Adicionar navegação ONG no app (OngNavigation.kt)
