# Bootstrap do Keycloak

Após iniciar os containers com `docker-compose up -d`:

1. Acesse http://localhost:8081
2. Login com admin / admin123
3. Crie o realm **mamae-contente**

4. Crie o client **mamae-contente-backend** (admin API):
   - Client ID: mamae-contente-backend
   - Client authentication: ON
   - Service accounts roles: ON
   - Standard flow: ON (default)
   - Vá em "Service Account Roles" → "Assign Role"
   - Selecione o realm **mamae-contente** (não master)
   - Atribua a role **manage-users** do realm-management
   - Atribua também as roles **view-realm** e **view-events** do realm-management *(necessárias para listar sessões ativas e último login)*
   - Anote o Client Secret gerado para usar como `KEYCLOAK_CLIENT_SECRET`

4.1. Habilite os eventos de auditoria no realm **mamae-contente**:
   - Vá em "Realm Settings" → aba "Events" → "User event settings"
   - Ative **Save events: ON** e defina **Expiration: 90 days** (`7776000` segundos)
   - Na aba "Admin event settings", ative **Save events: ON**

5. Crie o client **mamae-contente-mobile** (app):
   - Client ID: mamae-contente-mobile
   - Client authentication: OFF (public)
   - Standard flow: OFF (desabilitado)
   - **Direct Access Grants: ON** (necessário para login com senha)

6. Na aba "Realm Roles", crie as seguintes roles:

   **Módulo Comercial:**
   - `COMERCIAL`
   - `COMERCIAL_VENDA_EXCLUIR`
   - `COMERCIAL_CAIXA_VISUALIZAR`
   - `COMERCIAL_CAIXA_LANCAR`
   - `COMERCIAL_FIADO_CADASTRAR`
   - `COMERCIAL_ARTESANATO_VISUALIZAR`
   - `COMERCIAL_ARTESANATO_CADASTRAR`
   - `COMERCIAL_ARTESANATO_EXCLUIR`
   - `COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR`
   - `COMERCIAL_BAZAR_VISUALIZAR`
   - `COMERCIAL_BAZAR_CADASTRAR`
   - `COMERCIAL_BAZAR_EXCLUIR`
   - `COMERCIAL_PDV_REALIZAR`
   - `COMERCIAL_VENDA_AVULSA_REALIZAR`
   - `COMERCIAL_VENDA_VISUALIZAR`

   **Módulo ONG:**
   - `ONG`
   - `ONG_ITEMDOACAO_CADASTRAR`
   - `ONG_ITEMDOACAO_EXCLUIR`
   - `ONG_GESTANTE_CADASTRAR`
   - `ONG_GESTANTE_EXCLUIR`
   - `ONG_KIT_MONTAR`
   - `ONG_KIT_ENTREGAR`

   **Administração:**
   - `ADMIN`

7. Crie um usuário admin:
   - Username: admin
   - Email: admin@mamaecontente.org
   - Password: defina uma senha
   - **Required User Actions: deixe vazio** (remova UPDATE_PASSWORD se presente)
   - Na aba "Role Mappings", atribua a role `ADMIN`
