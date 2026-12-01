# CTI Insights

Sistema web para organizar e analisar dados comerciais de clientes da CTI Comunicação de Dados e Tecnologia LTDA. A aplicação recebe planilhas, valida e padroniza os registros, armazena os dados e apresenta indicadores e insights em um dashboard.

## Problema que o sistema resolve

Informações comerciais mantidas em planilhas podem ser inconsistentes e trabalhosas de consolidar. O CTI Insights automatiza parte desse processo: reduz a conferência manual, centraliza os dados dos clientes e facilita a análise da carteira por segmento, nível, faturamento, serviços e período de contratação.

## Funcionalidades

- Importação de planilhas XLS, XLSX e CSV.
- Validação dos dados no navegador e no backend.
- Limpeza e padronização dos registros antes do processamento.
- Histórico de importações e seus estados.
- Dashboard com indicadores e visualização dos resultados.
- Cálculo de estatísticas e geração de insights sobre os dados.
- Autenticação de usuários por token JWT.

## Arquitetura

O sistema é composto por três aplicações que se comunicam por HTTP e compartilham um banco PostgreSQL:

### Frontend — `frontend-vue`

Aplicação de interface feita com Vue 3 e Vite. Permite selecionar e ler planilhas, revisar os dados, acompanhar importações e consultar o dashboard. Usa Pinia para o estado da aplicação, Axios para chamadas HTTP, XLSX para leitura dos arquivos e Tailwind CSS para estilos.

O frontend **não** acessa o banco nem chama o Python diretamente. Ele envia requisições REST ao backend Java e usa o token JWT nas rotas protegidas.

### Backend — `backend-java`

API REST em Java 21 com Spring Boot, Spring Security, Spring Data JPA e JDBC. É responsável por autenticação JWT, autorização, validação dos dados recebidos e comunicação com o serviço Python. Também oferece as rotas usadas para consultar o histórico de lotes e os insights armazenados.

No envio de uma planilha, o Java faz uma segunda validação e encaminha as linhas aceitas ao Python por `POST /etl`. Nas consultas do dashboard, o Java lê os dados do PostgreSQL e devolve as respostas ao frontend.

### Processamento — `analytics-python`

Serviço em Python com FastAPI. Recebe do Java as linhas validadas, aplica as transformações definidas em `limpeza.py`, calcula estatísticas em `analise.py` com Pandas e SciPy, gera os insights e persiste os resultados usando SQLAlchemy e psycopg.

O serviço expõe `GET /saude` para verificação de disponibilidade e `POST /etl` para processamento. A documentação interativa da API fica em `/docs`.

### Banco de dados — PostgreSQL

O PostgreSQL guarda os dados da aplicação e os resultados das análises. O Python cria, quando necessário, as tabelas do schema `etl`, que incluem lotes, clientes, contratos e estatísticas. O Java também usa o banco para autenticação e consulta dos dados.

As conexões e credenciais são definidas localmente por configuração e variáveis de ambiente; não devem ser incluídas no repositório.

## Fluxo de uma importação

```text
Planilha
   │
   ▼
Frontend Vue: leitura e revisão dos dados
   │ POST /api/upload/validadas (JWT)
   ▼
Backend Java: validação e encaminhamento
   │ POST /etl (chave ETL, se configurada)
   ▼
API Python: limpeza, padronização e análise
   │
   ▼
PostgreSQL: gravação no schema etl
   │
   ├── Java consulta GET /api/lotes
   └── Java consulta GET /api/insights/{loteId}
           │
           ▼
       Dashboard Vue
```

## Estrutura do repositório

```text
.
├── analytics-python/
│   ├── README.md           # Configuração e execução do ETL
│   ├── .env.example        # Modelo de configuração local
│   ├── api.py              # API FastAPI para saúde, teste e processamento ETL
│   ├── main.py             # Orquestra limpeza, análise e gravação do lote
│   ├── limpeza.py          # Validação, limpeza e padronização
│   ├── analise.py          # Cálculos estatísticos do dashboard
│   ├── insights.py         # Geração de textos de apoio à análise
│   ├── banco.py            # Conexão e persistência no PostgreSQL
│   ├── config.py           # Leitura da configuração do banco
│   └── requirements.txt    # Dependências Python
├── backend-java/
│   ├── README.md           # Configuração e execução da API Java
│   ├── src/main/java/      # API REST, segurança, validação, serviços e modelos
│   ├── src/main/resources/ # Configuração local do Spring
│   ├── src/test/java/      # Testes automatizados
│   └── pom.xml             # Dependências e configuração Maven
├── frontend-vue/
│   ├── README.md           # Configuração e execução da interface
│   ├── src/components/     # Componentes reutilizáveis
│   ├── src/views/          # Telas, incluindo upload e dashboard
│   ├── src/stores/         # Estado de autenticação e upload
│   ├── src/services/       # Cliente HTTP
│   ├── src/router/         # Rotas da interface
│   └── package.json        # Scripts e dependências Node
└── README.md
```

## Guias de configuração e execução

Cada módulo tem um README próprio com sua responsabilidade, arquivos de configuração, comandos de inicialização e verificações:

- [Frontend Vue](./frontend-vue/README.md)
- [Backend Java](./backend-java/README.md)
- [Processamento Python](./analytics-python/README.md)

Para executar o sistema completo, configure primeiro o banco e as chaves de comunicação. Depois inicie Python, Java e frontend, cada um em seu próprio terminal. Não versione senhas, tokens ou arquivos `.env`.

## Deploy em produção

- **Frontend (Vercel):** https://datavision-insights.vercel.app/
- **Backend Java (Render):** https://datavision-backend-java.onrender.com
- **Processamento Python (Render):** https://datavision-analytics-python.onrender.com (`/saude` e `/docs`)
