# Projeto Mamãe Contente — Anchored Summary

## Objective
Full-stack mobile + backend system for NGO management — bazar/event sales (PDV), donation tracking, gestational kit assembly/delivery, financial dashboard (caixa/fiado/doações financeiras), and admin user/role management.

## Architecture (Real Stack)
- **Backend:** Java 21, Spring Boot 3.4.2, Spring Data JPA, Flyway (`V1`–`V7`), Oracle Free 23c, Keycloak 26.0 (OAuth2/JWT + Admin Client), Cloudinary, Actuator, Nginx reverse proxy (rate limiting 30r/s)
- **Mobile:** Android Kotlin, Jetpack Compose, Material 3, Hilt/Dagger, Retrofit, Coil, EncryptedSharedPreferences, Direct Access Grants (ROPC) login — 26 Compose screens, 16 ViewModels, 10 ApiServices + 10 `Fake*ApiService` (`mock` flavor)

## Work State
### Completed Baseline
- **Auth & RBAC:** Keycloak 26 integration, OAuth2 resource server, automatic 401 token refresh (`AuthInterceptor`), role-based access (`ADMIN`, `COMERCIAL`, `ONG`)
- **Backend Modules:** Artesanato, ItemDoacao, EventoBazar, Venda/VendaAvulsa/VendaQuery, Caixa/Fiado, DoacaoFinanceira, Gestante, Kit, AdminUser, Image upload — with Testcontainers (Oracle Free) + RBAC test suites
- **Mobile Modules:** Login, Home, ModuleSelection, Comercial (Artesanato, Bazar, PDV, Venda Avulsa, Vendas, Fiado, Caixa, Doação Financeira), ONG (Item Doação, Gestante, Kit), Admin (Users, Permissions, PermissionsList)
- **Engineering Ecosystem:** `GEMINI.md` rules + `.agents/skills/` (`mamae-stabilization-audit`, `mamae-pr-reviewer`, `mamae-mobile-qa-usability`, `mamae-docs-sync`)

### Current Focus — Fase 0 (Estabilização da `master`)
- **Onda 1 (em andamento):** higiene de repositório (`.gitignore`, untracking `.superpowers/sdd` e `.idea`), fix de env `application-prod.yaml` + healthcheck Oracle no `docker-compose.yml`, CI Backend + Mobile (`ci.yml`), alinhamento `master` no `deploy.yml`
- **Onda 2 (próxima):** auditoria estrutural/funcional por módulo (Back + Mobile), remoção de duplicidades (ex.: `VendaListagemScreen` vs `VendaListaScreen`)
- **Onda 3 (seguinte):** cobertura de testes no Mobile (ViewModels + Compose UI/Maestro), homologação local em Emulador + USB (`adb reverse`) e documentação viva (DER/MER, Domínio, Casos de Uso, Sequência crítica e Manual de Usabilidade)

## Key Local Ports
- Backend API: `8080`
- Keycloak: `8081`
- Oracle Free 23c: `1521` (`FREEPDB1`)
- Nginx: `80`/`443`
