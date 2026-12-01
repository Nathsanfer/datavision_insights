# CTI Insights (DataVision Insights)

Sistema web para organizar, validar e analisar dados comerciais de clientes da **CTI Comunicação de Dados e Tecnologia LTDA**. A aplicação recebe planilhas (`.xls`, `.xlsx` e `.csv`), valida e padroniza os registros, persiste os dados analíticos em um banco PostgreSQL e apresenta indicadores, gráficos e insights em um dashboard interativo.

## Papel de cada pasta

| Pasta | Papel na arquitetura | Stack principal |
| --- | --- | --- |
| [`frontend-vue/`](./frontend-vue/README.md) | Interface web (SPA) para autenticação, leitura e pré-validação de planilhas no navegador, envio ao backend, histórico, gestão de conta e dashboard com gráficos. | Vue 3, Vite, Pinia, Vue Router, Axios, Tailwind CSS, Chart.js, SheetJS (`xlsx`) |
| [`backend-java/`](./backend-java/README.md) | API REST principal. Faz autenticação/autorização JWT, revalida os dados recebidos do frontend, encaminha lotes para o Python e serve histórico/insights para o frontend. | Java 21, Spring Boot 4.1.1, Spring Security, Spring Data JPA, JJWT |
| [`analytics-python/`](./analytics-python/README.md) | Serviço de ETL e análise estatística. Limpa e padroniza os registros, calcula indicadores (média, mediana, desvio padrão, quartis, correlação), gera insights e grava no schema `etl`. | Python 3.12, FastAPI, Uvicorn, Pydantic, pandas, NumPy, SciPy, SQLAlchemy, psycopg |

## Arquitetura e comunicação

```mermaid
flowchart LR
    U["Usuário (Navegador)"] --> FE["frontend-vue (Vercel)"]
    FE -- "REST + JWT (HTTPS)" --> BE["backend-java (Render / Docker)"]
    BE -- "POST /etl + X-ETL-Key" --> PY["analytics-python (Render / FastAPI)"]
    BE -- "JPA / JDBC (usuarios, consultas)" --> DB[("PostgreSQL / Neon")]
    PY -- "SQLAlchemy / psycopg (schema etl)" --> DB
```

- O **Frontend** nunca acessa o banco nem o serviço Python diretamente; toda comunicação passa pelo **Backend Java**.
- O **Backend Java** autentica usuários (`Usuario`) e consulta lotes/insights no **Neon/PostgreSQL**, delegando a gravação dos dados analíticos (schema `etl`) ao **Analytics Python**.

## URLs de produção

- **Frontend (Vercel):** https://datavision-insights.vercel.app/
- **Backend Java (Render):** https://datavision-backend-java.onrender.com
- **Analytics Python (Render):** https://datavision-analytics-python.onrender.com (`/saude`, `/docs`, `/redoc`)

## Ordem para rodar localmente

> Para que toda a cadeia funcione sem erros de conexão, suba os serviços na ordem abaixo (cada um em seu próprio terminal):

1. **Banco de dados (Neon / PostgreSQL):** garanta que as credenciais do PostgreSQL estão configuradas em `analytics-python/.env` e `backend-java/src/main/resources/application.properties`.
2. **Serviço Python (`analytics-python/`):** inicie o FastAPI na porta `8000` (veja o passo a passo em [analytics-python/README.md](./analytics-python/README.md)).
3. **Backend Java (`backend-java/`):** defina `JWT_SECRET_BASE64` (e `ETL_API_KEY` se configurada) e suba o Spring Boot na porta `8081` (veja [backend-java/README.md](./backend-java/README.md)).
4. **Frontend Vue (`frontend-vue/`):** instale as dependências e rode `npm run dev` na porta `5173` (veja [frontend-vue/README.md](./frontend-vue/README.md)).

## Estrutura do repositório

```text
.
├── analytics-python/   # ETL, limpeza, estatísticas e API FastAPI
├── backend-java/       # API REST Spring Boot, JWT, validações e Dockerfile
├── frontend-vue/       # SPA Vue 3 + Vite + Tailwind + Chart.js + vercel.json
├── render.yaml         # Blueprint do Render para Python e Backend Java
└── README.md           # Visão geral do projeto
```

## Guias por módulo

- [Frontend Vue (`frontend-vue/README.md`)](./frontend-vue/README.md)
- [Backend Java (`backend-java/README.md`)](./backend-java/README.md)
- [Analytics Python (`analytics-python/README.md`)](./analytics-python/README.md)
