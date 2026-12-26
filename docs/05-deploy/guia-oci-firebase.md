# Guia de Publicação — OCI Always Free + DuckDNS + Firebase App Distribution (`v2.0.0`)

Este guia descreve o passo a passo para colocar o **Projeto Mamãe Contente** em produção com **custo R\$ 0/mês**, **HTTPS válido (Let's Encrypt)**, **Backend multi-instância stateless** e distribuição do app Android para voluntárias via **Firebase App Distribution**.

---

## 1. Domínios Gratuitos (DuckDNS)

1. Acesse [duckdns.org](https://www.duckdns.org/) e entre com sua conta Google/GitHub.
2. Crie **2 subdomínios gratuitos** (a conta grátis permite até 5):
   * `api-mamaecontente` → `api-mamaecontente.duckdns.org`
   * `auth-mamaecontente` → `auth-mamaecontente.duckdns.org`
3. Assim que criar a VM na OCI (passo 2), aponte ambos os subdomínios para o **IP público fixo** da VM.

---

## 2. Servidor Gratuito na Oracle Cloud (OCI Always Free)

1. Crie/acesse sua conta em [cloud.oracle.com](https://cloud.oracle.com/) (região **Brazil East — São Paulo** ou **US East**).
2. Crie uma instância **Compute → Instances → Create Instance**:
   * **Image:** Ubuntu 24.04 (ou 22.04) Minimal aarch64.
   * **Shape:** `VM.Standard.A1.Flex` (**Always Free**: até 4 OCPUs e 24 GB RAM — recomendado 2 OCPUs / 12 GB RAM ou 4 OCPUs / 24 GB RAM).
   * **Networking:** marque **Assign a public IPv4 address**.
   * **SSH Keys:** salve a chave privada `.key` para acesso SSH e GitHub Actions (`OCI_SSH_PRIVATE_KEY`).
3. Libere as portas **80** e **443** na **VCN → Security Lists → Ingress Rules** (`0.0.0.0/0`, TCP `80` e `443`) e no firewall da VM (confira o número da regra `REJECT` com `sudo iptables -L INPUT --line-numbers` antes de inserir):
   ```bash
   sudo iptables -L INPUT --line-numbers
   sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 80 -j ACCEPT
   sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 443 -j ACCEPT
   sudo netfilter-persistent save
   ```
4. Instale Docker + Docker Compose plugin na VM Ubuntu:
   ```bash
   curl -fsSL https://get.docker.com | sh
   sudo usermod -aG docker $USER
   newgrp docker
   ```

---

## 3. Subir a Stack Multi-Instância + HTTPS (Let's Encrypt)

1. Clone o repositório na VM e configure `.env.prod`:
   ```bash
   git clone https://github.com/jpfcarvalho/projeto-mamae-contente.git
   cd projeto-mamaecontente
   cp .env.prod.example .env.prod
   nano .env.prod
   ```
   Preencha:
   * `API_DOMAIN=api-mamaecontente.duckdns.org`
   * `AUTH_DOMAIN=auth-mamaecontente.duckdns.org`
   * `BACKEND_REPLICAS=2` (múltiplas instâncias stateless balanceadas pelo Nginx)
   * `DB_POOL_MAX=5` (evita esgotar conexões do Oracle com múltiplas instâncias)
   * Credenciais reais do **Oracle**, **Keycloak** e trio do **Cloudinary** (`CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`).
2. Emita o certificado HTTPS gratuito (Let's Encrypt) cobrindo os dois subdomínios (emissão inicial com `--standalone` antes de subir o Nginx):
   ```bash
   docker compose -f docker-compose.prod.yml --env-file .env.prod --profile certbot run --rm -p 80:80 certbot certonly \
     --standalone -d api-mamaecontente.duckdns.org -d auth-mamaecontente.duckdns.org \
     --email seu-email@exemplo.com --agree-tos --no-eff-email
   ```
   Para renovação automática após o Nginx estar no ar (agendar no `crontab` mensalmente):
   ```bash
   docker compose -f docker-compose.prod.yml --env-file .env.prod --profile certbot run --rm certbot renew --webroot -w /var/www/certbot
   docker compose -f docker-compose.prod.yml --env-file .env.prod exec nginx nginx -s reload
   ```
3. Suba a stack de produção (2 instâncias do Backend + Keycloak/PostgreSQL dedicado + Nginx HTTPS):
   * **Com Oracle Autonomous Database (ADB Always Free):**
     ```bash
     docker compose -f docker-compose.prod.yml --env-file .env.prod up -d
     ```
   * **Com Oracle Free em container local na VM:**
     ```bash
     docker compose -f docker-compose.prod.yml --env-file .env.prod --profile local-oracle up -d
     ```
4. Verifique saúde e escalabilidade:
   ```bash
   docker compose -f docker-compose.prod.yml --env-file .env.prod ps
   curl -I https://api-mamaecontente.duckdns.org/actuator/health
   ```
   *(Deve retornar `HTTP/2 200` com `{"status":"UP"}`.)*

### Deploy Automático (GitHub Actions)
Cadastre em **GitHub → Settings → Secrets and variables → Actions**:
* `OCI_VPS_IP`: IP público da VM OCI
* `OCI_VPS_USER`: `ubuntu`
* `OCI_SSH_PRIVATE_KEY`: conteúdo da chave privada SSH

Todo merge na `master` gera automaticamente a imagem multi-arch (`linux/amd64` + `linux/arm64`) no GHCR e atualiza as réplicas na OCI com **graceful shutdown** (`30s`).

---

## 4. Gerar APK Assinado `v2.0.0` (`prodRelease` com R8/ProGuard)

1. Gere sua keystore de release uma única vez (guarde o arquivo `.jks` em local seguro — **nunca commite no Git!**):
   ```powershell
   keytool -genkeypair -v -keystore mobile/mamae-release.jks -alias mamaecontente -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Crie `mobile/keystore.properties` (já ignorado pelo `.gitignore`):
   ```properties
   storeFile=mamae-release.jks
   storePassword=SUA_SENHA_KEYSTORE
   keyAlias=mamaecontente
   keyPassword=SUA_SENHA_CHAVE
   ```
3. Compile o APK de produção otimizado com R8/ProGuard:
   ```powershell
   cd mobile
   .\gradlew.bat assembleProdRelease "-Dorg.gradle.java.home=C:/Program Files/Java/jdk-17" `
     -PPROD_BASE_URL=https://api-mamaecontente.duckdns.org/ `
     -PPROD_KEYCLOAK_URL=https://auth-mamaecontente.duckdns.org
   ```
   APK gerado em: `mobile/app/build/outputs/apk/prod/release/app-prod-release.apk`.

---

## 5. Distribuir para Voluntárias via Firebase App Distribution (Grátis)

1. Crie um projeto gratuito no [Firebase Console](https://console.firebase.google.com/) (plano Spark — R\$ 0).
2. Adicione um app Android com package name `com.projeto.mamaecontente`.
3. No menu lateral, abra **Release & Monitor → App Distribution**:
   * Crie o grupo **`voluntarias`** e adicione os e-mails das voluntárias.
   * Faça upload de `app-prod-release.apk`, escreva as notas da versão (`v2.0.0`) e clique em **Distribuir**.
4. Cada voluntária recebe o convite no e-mail, instala o **Firebase App Tester** uma única vez e passa a receber atualizações com 1 toque.
