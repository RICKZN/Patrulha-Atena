# Patrulha Atena — v2.0 (PPA 2026 | IFBA Brumado - BA)

Projeto evoluido a partir da estrutura original (`geo-ref-api-main` + `patrulha-atena-app-main`), implementando todos os requisitos do **Documento de Visao - PPA**.

## Estrutura do Projeto
- `geo-ref-api-main/` — Back-end em **Spring Boot 3 (Java 17)**, pacote `com.ifba.tide`, com Spring Security + JWT, JPA (H2/PostgreSQL), Auditoria LGPD e exportacao de relatorios CSV.
- `patrulha-atena-app-main/` — Front-end em **Vue.js 3 + Vite + Leaflet (OpenStreetMap)** mantendo o componente `src/componentes/MapaOcorrencias.vue`.
- `docker-compose.yml` — Implantacao rapida em container para apresentacao ou servidor VPS Linux.

## Requisitos Atendidos do Documento de Visao
1. **Dois Modulos com Autenticacao e Permissoes (JWT):** Modulo da Policia Militar (`AGENTE`) e Modulo da Mulher (`VITIMA`).
2. **Notificacao Automatica de Medida Protetiva:** Ao registrar uma ocorrencia, o sistema verifica automaticamente se ha medida restritiva ativa e dispara alerta critico.
3. **Georreferenciamento de Rondas (OpenStreetMap):** Mapa centralizado em Brumado/BA exibindo viaturas e zonas de ocorrencia.
4. **Cadastro de Viaturas com Filtro por Area de Cobertura.**
5. **Canal de Comunicacao Direta** entre vitimas e agentes + orientacoes (180/190).
6. **Gerador Automatizado de Relatorios** (painel consolidado + download CSV).
7. **Registro de Atividades / Auditoria (LGPD)** e dados ficticios pre-carregados (`DataSeeder`).

## Como Executar

### Opcao 1: Localmente
1. **Back-end:**
```bash
cd geo-ref-api-main
mvn spring-boot:run
```
2. **Front-end:**
```bash
cd patrulha-atena-app-main
npm install
npm run dev
```
Acesse: `http://localhost:5173`

### Opcao 2: Docker (VPS / Local)
```bash
docker compose up --build
```

## Credenciais de Demonstracao (Dados Ficticios)
- **Agente PM:** `agente@patrulhaatena.ba.gov.br` | Senha: `123456`
- **Mulher Assistida:** `maria@exemplo.com` | Senha: `123456`
