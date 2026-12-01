# Backend Java

Este módulo é a API principal do CTI Insights. Ele autentica usuários, protege as rotas privadas, valida os dados recebidos do frontend, encaminha os uploads ao serviço Python e consulta no PostgreSQL os lotes e insights apresentados na interface.

## O que esta parte faz

- Expõe endpoints REST para autenticação, upload, histórico e insights.
- Autentica as requisições protegidas por JWT.
- Valida novamente os dados enviados pelo frontend antes de processá-los.
- Envia as linhas válidas à API Python em `POST /etl`.
- Lê os dados do PostgreSQL para responder às consultas do dashboard.

## Estrutura principal

```text
src/main/java/com/cti/backend_java/
├── config/       # Propriedades e configuração da aplicação
├── controllers/  # Endpoints REST
├── dto/          # Formatos de entrada e saída da API
├── models/       # Entidades persistidas pelo Spring Data JPA
├── repository/   # Acesso às entidades
├── security/     # Filtro JWT e serviços de autenticação
└── services/     # Validação, upload e integração com o Python
```

## Configuração local

Configure `src/main/resources/application.properties`. Esse arquivo é ignorado pelo `.gitignore` do módulo para evitar que configurações locais e credenciais sejam adicionadas ao Git.

Use este modelo, substituindo os valores de exemplo pelos dados do seu banco. **Não coloque usuário ou senha dentro da URL JDBC**; eles ficam nas propriedades próprias:

```properties
spring.datasource.url=jdbc:postgresql://seu-host-postgresql:5432/nome-do-banco?sslmode=require
spring.datasource.username=usuario-do-banco
spring.datasource.password=sua-senha
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update

server.port=8081
app.jwt.secret-base64=${JWT_SECRET_BASE64}
app.etl.url=http://localhost:8000/etl
app.etl.key=${ETL_API_KEY:}
```

O banco deve ser o mesmo configurado em `analytics-python/.env`. A chave `ETL_API_KEY`, se utilizada, deve ter o mesmo valor no `.env` Python e no ambiente do processo Java. O Java não lê automaticamente o `.env` Python.

### Chave JWT no CMD

O segredo JWT deve ser Base64 e conter pelo menos 32 bytes aleatórios. Gere uma vez no CMD interativo e mantenha o mesmo valor entre reinicializações para que os tokens existentes continuem válidos:

```cmd
for /f %i in ('python -c "import base64,secrets; print(base64.b64encode(secrets.token_bytes(32)).decode())"') do set "JWT_SECRET_BASE64=%i"
```

Se `ETL_API_KEY` estiver preenchida no `.env` Python, defina no mesmo CMD a mesma chave antes de iniciar o Java:

```cmd
set "ETL_API_KEY=mesmo-valor-configurado-no-env-python"
```

Não publique nem envie esses valores. As variáveis definidas com `set` valem somente para a janela atual do CMD; inicie o Java nessa mesma janela.

## Executar no Windows

Pré-requisitos: JDK 21, PostgreSQL acessível e a API Python configurada e ativa na porta `8000`. Abra o CMD na raiz do repositório:

```cmd
cd backend-java
.\mvnw.cmd spring-boot:run
```

O backend inicia na porta `8081`. Para compilação e testes Maven:

```cmd
.\mvnw.cmd test
```

## Principais rotas

- `POST /api/auth/login`: autenticação e emissão do JWT.
- `POST /api/upload/validadas`: valida e encaminha as linhas ao Python.
- `GET /api/lotes`: lista o histórico de importações.
- `GET /api/insights/{loteId}`: retorna os insights de um lote.

As rotas de upload, histórico, insights e administração exigem um token JWT válido. Login e cadastro são públicos.

## Deploy

- **API em produção (Render):** https://datavision-backend-java.onrender.com
- **Build:** Docker (`Dockerfile` na raiz de `backend-java/`) via `render.yaml`.
