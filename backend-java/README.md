# Backend Java (`backend-java/`)

API REST principal do **CTI Insights**. Responsável por autenticação e autorização com JWT, revalidação de dados no servidor, orquestração dos uploads com o serviço Python e consulta dos lotes e insights armazenados no PostgreSQL.

## Stack e Deploy

- **Linguagem e Framework:** Java 21, Spring Boot 4.1.1
- **Módulos Spring:** Spring Web (`spring-boot-starter-webmvc`), Spring Security, Spring Data JPA / Hibernate, Bean Validation (`spring-boot-starter-validation`)
- **Autenticação e Banco:** JJWT (`0.12.6`) e driver JDBC PostgreSQL
- **Empacotamento em produção:** Docker (`Dockerfile` multi-stage Maven + Eclipse Temurin 21 JRE Alpine) via `render.yaml`
- **URL em produção (Render):** https://datavision-backend-java.onrender.com

## Funções e regra de ouro (*Never Trust the Client*)

- **Autenticação e autorização:** cadastro, login com emissão de token JWT, controle de perfil (`ADMIN` e usuário padrão) e filtro `JwtAuthenticationFilter` em todas as rotas privadas.
- **Validação no servidor:** toda entrada recebida do frontend passa por Bean Validation nos DTOs e regras de negócio em `ClienteValidacaoService` / `UploadService` antes de seguir adiante. Mesmo que o frontend já valide no navegador, o backend **sempre revalida** (*never trust the client*).
- **Chamada ao Python:** após validar o lote recebido em `POST /api/upload/validadas`, o `PythonEtlService` envia as linhas aceitas para `POST /etl` no serviço Python (com o cabeçalho `X-ETL-Key`).
- **Separação de persistência:** o Backend Java **só grava a entidade `Usuario`** (contas e autenticação) no PostgreSQL. A criação e gravação das tabelas analíticas do schema `etl` (lotes, clientes, contratos, estatísticas e insights) são responsabilidade exclusiva do **Analytics Python** — o Java apenas consulta essas tabelas para devolver ao dashboard.

## Endpoints principais

| Método e Rota | Acesso | Descrição |
| --- | --- | --- |
| `POST /api/auth/cadastro` | Público | Cadastro de novo usuário |
| `POST /api/auth/login` | Público | Autenticação e emissão de token JWT |
| `GET /api/auth/me` | Autenticado | Dados do usuário autenticado |
| `PUT /api/auth/me` | Autenticado | Atualização dos dados do próprio perfil |
| `GET /api/publico` | Público | Endpoint público de verificação |
| `GET /api/privado` | Autenticado | Endpoint privado de verificação |
| `POST /api/clientes/validar` | Autenticado | Validação de clientes no servidor |
| `POST /api/upload/validadas` | Autenticado | Recebe linhas validadas, revalida e envia ao Python (`POST /etl`) |
| `GET /api/lotes` | Autenticado | Lista o histórico de lotes processados |
| `DELETE /api/lotes/{id}` | `ADMIN` | Remove um lote |
| `DELETE /api/clientes/**` | `ADMIN` | Remove registros de clientes |
| `GET /api/insights/ultimo` | Autenticado | Retorna os insights do último lote |
| `GET /api/insights/{loteId}` | Autenticado | Retorna os insights de um lote específico |
| `GET /admin/user/user` | `ADMIN` | Lista usuários cadastrados |
| `PATCH /admin/user/{id}/status` | `ADMIN` | Altera status de um usuário |
| `PATCH /admin/user/{id}/perfil` | `ADMIN` | Altera perfil de um usuário |
| `DELETE /admin/user/{id}` | `ADMIN` | Exclui um usuário |

## Arquitetura e organização

```text
src/main/java/com/cti/backend_java/
├── config/       # SecurityConfig (CORS + filtros), AppProperties, EtlSchemaInitializer, ApiException
├── controllers/  # Endpoints REST e ErroHandler (@RestControllerAdvice)
├── dto/          # Contratos de entrada/saída com Java record e Bean Validation
├── models/       # Entidades JPA (Usuario e modelos de domínio) e enums
├── repository/   # Interfaces Spring Data JPA (UsuarioRepository, ClienteRepository, ConsultorRepository)
├── security/     # JwtService (JJWT) e JwtAuthenticationFilter
└── services/     # AuthService, UploadService, ClienteValidacaoService, PythonEtlService, Colunas
```

### Fluxo de requisição

```mermaid
flowchart LR
    REQ["Requisição HTTP"] --> JWT["JwtAuthenticationFilter"]
    JWT --> CTRL["Controller (REST + @Valid)"]
    CTRL --> SRV["Service (Regras + Revalidação)"]
    SRV --> REPO["Repository / JDBC (PostgreSQL)"]
    SRV -- "POST /etl + X-ETL-Key" --> PY["Analytics Python"]
    CTRL -. "Exceções" .-> ERR["ErroHandler (@RestControllerAdvice)"]
```

### Padrões adotados

- **Injeção de dependência por construtor:** controllers, serviços e filtros recebem suas dependências via construtor (sem `@Autowired` em atributos), facilitando testes e garantindo imutabilidade.
- **DTOs com `record`:** `LoginRequest`, `CadastroRequest`, `LoginResponse`, `UsuarioResponse`, `AtualizarMeRequest`, `UploadDtos`, etc. usam `record` do Java para contratos enxutos e imutáveis.
- **Tratamento centralizado de erros:** `ErroHandler` (`@RestControllerAdvice`) intercepta `ApiException` e `MethodArgumentNotValidException`, padronizando respostas JSON de erro HTTP.

### Mapa de classes principais

| Camada | Classes principais |
| --- | --- |
| **Controllers** | `AuthController`, `UploadController`, `LotesController`, `InsightsController`, `ClienteValidacaoController`, `AdminUsuarioController`, `ErroHandler` |
| **Services** | `AuthService`, `UploadService`, `ClienteValidacaoService`, `PythonEtlService`, `Colunas` |
| **Security & Config** | `SecurityConfig`, `JwtService`, `JwtAuthenticationFilter`, `AppProperties`, `ApiException`, `EtlSchemaInitializer` |
| **Repositories** | `UsuarioRepository`, `ClienteRepository`, `ConsultorRepository` |

## Configuração e execução local

Configure `src/main/resources/application.properties` (ou defina as variáveis de ambiente equivalentes):

```properties
spring.datasource.url=jdbc:postgresql://seu-host-postgresql:5432/nome-do-banco?sslmode=require
spring.datasource.username=usuario-do-banco
spring.datasource.password=sua-senha
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update

server.port=8081
app.jwt.secret-base64=${JWT_SECRET_BASE64}
app.etl.url=${ETL_URL:http://localhost:8000/etl}
app.etl.key=${ETL_API_KEY}
```

### Gerar `JWT_SECRET_BASE64` e rodar no Windows

O segredo JWT precisa estar em Base64 e ter pelo menos **32 bytes (256 bits)**:

```powershell
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String((1..32 | ForEach-Object { [byte](Get-Random -Minimum 0 -Maximum 256) }))
cd backend-java
.\mvnw.cmd spring-boot:run
```

O servidor inicia na porta `8081`. Para compilar ou rodar testes:

```cmd
.\mvnw.cmd test
```
