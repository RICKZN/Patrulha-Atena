# Patrulha Atena

Sistema web de apoio à Ronda Maria da Penha, com módulos para equipe policial e mulheres assistidas. O frontend apresenta cadastros, ocorrências, comunicação e mapas; o backend expõe a API REST, aplica autenticação e persiste os dados.

## Estrutura do projeto

```text
Patrulha-Atena-main/
├── Dockerfile                         # Compila o frontend e o incorpora ao backend
└── patrulha-atena-v2/
    ├── docker-compose.yml              # Definição dos serviços em containers
    ├── geo-ref-api-main/               # Backend Spring Boot
    │   ├── src/main/java/com/ifba/atena/
    │   │   ├── config/                 # Segurança, JWT, CORS e dados iniciais
    │   │   ├── controller/             # Endpoints REST e rotas da SPA
    │   │   ├── dto/                    # Objetos de entrada da API
    │   │   ├── model/                  # Entidades persistidas
    │   │   ├── repository/             # Acesso a dados com Spring Data JPA
    │   │   └── service/                # Regras de negócio e auditoria
    │   └── src/main/resources/         # Configurações do Spring
    └── patrulha-atena-app-main/        # Frontend Vue 3 + Vite
        └── src/
            ├── componentes/            # Menu lateral e mapa
            ├── router/                 # Rotas da aplicação
            ├── services/               # Cliente HTTP da API
            ├── utils/                  # Apoio à demonstração
            └── views/                  # Login e módulos Polícia/Mulher
```

## Frontend

O frontend usa **Vue 3**, **Vite**, **Vue Router**, **Axios** e **Leaflet** com mapas do OpenStreetMap.

- `src/main.js` inicia a aplicação e registra o roteador e os estilos do mapa.
- `src/router/index.js` define as telas `/`, `/policia` e `/mulher`.
- `src/views/Login.vue` realiza o login e mantém o token e os dados da sessão no `localStorage`.
- `src/views/ModuloPolicia.vue` e `ModuloMulher.vue` apresentam as funções dos dois perfis.
- `src/componentes/MapaOcorrencias.vue` e `SidebarMenu.vue` são componentes compartilhados.
- `src/services/api.js` configura o Axios. O endereço da API vem de `VITE_API_URL`; sem essa variável, usa `/api`. O cliente inclui `Authorization: Bearer <token>` nas chamadas quando há sessão.

Para desenvolvimento local, configure `VITE_API_URL` para apontar ao backend em `http://localhost:8080/api`.

## Backend

O backend usa **Java 17**, **Spring Boot 3.2.5**, **Spring Web**, **Spring Security**, **Spring Data JPA** e **PostgreSQL**.

- `AtenaApplication.java` inicia o Spring Boot.
- `controller/` recebe as requisições HTTP e organiza as rotas de autenticação, gestão e ocorrências.
- `service/` concentra operações como registro de ocorrências e auditoria.
- `model/` contém entidades como `Usuario`, `Ocorrencia`, `Viatura`, `Agressor`, `MedidaProtetiva` e `MensagemComunicacao`.
- `repository/` consulta e grava entidades pelo JPA.
- `config/SecurityConfig.java`, `JwtAuthFilter.java` e `JwtService.java` configuram autenticação sem sessão, com token JWT e perfis `AGENTE`, `VITIMA` e `ADMIN`.
- `config/DataSeeder.java` insere registros fictícios quando o banco ainda não possui usuários.

A aplicação guarda a última posição cadastrada da assistida e das viaturas. O envio de coordenadas depende do recurso de localização iniciado no frontend; a API não obtém localização apenas por e-mail ou telefone.

## API REST

A base é `/api`. Nas rotas protegidas, envie o token retornado no login no cabeçalho:

```http
Authorization: Bearer <token>
```

### Autenticação

| Método | Rota | Uso |
|---|---|---|
| `POST` | `/api/auth/login` | Autentica e retorna token e dados do usuário. Corpo: `{"email":"...","senha":"..."}`. |
| `POST` | `/api/auth/registrar` | Registra usuário. Se o perfil não for enviado, o backend define `VITIMA`. |

### Rotas principais

| Métodos e rotas | Recurso |
|---|---|
| `GET /api/usuarios/vitimas`, `POST /api/usuarios`, `PATCH /api/usuarios/{id}/localizacao`, `DELETE /api/usuarios/{id}` | Assistidas e posição da assistida. A atualização de posição recebe `latitude` e `longitude`. |
| `GET /api/agressores/mapa`, `GET /api/agressores/vitima/{vitimaId}`, `POST /api/agressores`, `DELETE /api/agressores/{id}` | Cadastro e consulta de agressores vinculados a uma assistida. |
| `GET /api/medidas`, `GET /api/medidas/vitima/{vitimaId}`, `POST /api/medidas`, `DELETE /api/medidas/{id}` | Medidas protetivas. |
| `GET /api/viaturas`, `GET /api/viaturas/posicoes`, `POST /api/viaturas`, `PATCH /api/viaturas/{id}/localizacao`, `DELETE /api/viaturas/{id}` | Viaturas e atualização de coordenadas. A listagem aceita o parâmetro opcional `area`. |
| `POST /api/ocorrencias`, `GET /api/ocorrencias`, `GET /api/ocorrencias/vitima/{vitimaId}`, `PATCH /api/ocorrencias/{id}/status`, `DELETE /api/ocorrencias/{id}` | Registro, consulta, atualização de status e exclusão de ocorrências. |
| `GET /api/mensagens/vitima/{vitimaId}`, `GET /api/mensagens`, `POST /api/mensagens` | Comunicação entre assistida e equipe policial. |
| `GET /api/notificacoes`, `PATCH /api/notificacoes/{id}/lida` | Consulta e marcação de notificações internas. |
| `GET /api/relatorios/resumo`, `GET /api/relatorios/exportar-csv` | Resumo de indicadores e exportação de ocorrências em CSV. |
| `GET /api/auditoria` | Consulta dos registros recentes de auditoria. |

As rotas de gestão de viaturas, relatórios, auditoria e cadastro de agressores são restritas ao perfil `AGENTE`. A leitura de posições das viaturas é permitida a `AGENTE` e `VITIMA`; as demais rotas `/api/**` exigem autenticação. O controlador também verifica se a assistida pode consultar ou enviar mensagens apenas para a própria conta.

## Executar localmente

### Requisitos

- Java 17 e Maven
- Node.js 20 ou compatível e npm
- PostgreSQL acessível pelo computador

### 1. Iniciar o backend

No PowerShell, configure a conexão com o PostgreSQL. Para banco local sem SSL, defina a URL diretamente; em implantação, use as variáveis de ambiente e a conexão SSL configurada no projeto.

```powershell
cd patrulha-atena-v2/geo-ref-api-main
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/patrulha_atena"
$env:PGUSER = "postgres"
$env:PGPASSWORD = "sua-senha-local"
$env:JWT_SECRET = "defina-um-segredo-longo-e-aleatorio"
mvn spring-boot:run
```

O backend inicia na porta `8080`. As demais opções de banco estão em `src/main/resources/application.properties`; a URL padrão desse arquivo exige SSL. O Hibernate atualiza o esquema (`ddl-auto=update`). Não use senhas de demonstração nem o segredo JWT padrão em produção.

### 2. Iniciar o frontend

Em outro terminal:

```powershell
cd patrulha-atena-v2/patrulha-atena-app-main
$env:VITE_API_URL = "http://localhost:8080/api"
npm install
npm run dev
```

Abra `http://localhost:5173`. O navegador deve conseguir acessar o backend na porta `8080`.

## Docker

O `Dockerfile` na raiz do repositório compila o frontend e copia os arquivos gerados para o backend, que serve a aplicação e a API pela porta `8080`. A conexão com o PostgreSQL e `JWT_SECRET` precisam ser fornecidos ao container.

O `docker-compose.yml` em `patrulha-atena-v2/` define frontend e backend separados. Na configuração atual, ele não repassa as variáveis necessárias do PostgreSQL nem configura o encaminhamento de `/api` do Nginx para o backend; esses pontos precisam ser ajustados antes de usá-lo como implantação integrada.

## Dados de demonstração

O `DataSeeder` cria contas e registros fictícios somente quando a tabela de usuários está vazia. Para demonstração, as contas de exemplo estão no próprio `DataSeeder`; não cadastre dados pessoais reais em uma instalação de teste.
