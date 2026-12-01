# Processamento Python

Este módulo recebe do backend Java as linhas validadas, transforma os dados comerciais, calcula estatísticas e insights e grava os resultados no PostgreSQL.

## O que esta parte faz

- Expõe uma API HTTP com FastAPI.
- Limpa e padroniza valores de clientes, segmentos, serviços, faturamento e datas.
- Calcula indicadores estatísticos e gera os dados consumidos pelo dashboard.
- Cria, quando necessário, as tabelas do schema `etl` e grava lotes, clientes, contratos e resultados.

O Python não recebe uploads diretamente do navegador. O fluxo normal é o frontend enviar as linhas ao Java, que chama `POST /etl` neste serviço.

## Arquivos principais

- `api.py`: rotas `GET /saude`, `POST /etl` e `POST /testar`.
- `main.py`: coordena o processamento de cada lote.
- `limpeza.py`: valida, limpa, converte e padroniza dados.
- `analise.py` e `insights.py`: calculam estatísticas e montam os insights.
- `banco.py`: conecta ao PostgreSQL, inicializa o schema `etl` e persiste os dados.
- `config.py`: carrega a configuração do banco de `analytics-python/.env`.
- `requirements.txt`: dependências Python.

## Configurar o banco e a chave ETL

No CMD, estando na pasta `analytics-python`, crie o arquivo local a partir do modelo:

```cmd
if not exist .env copy .env.example .env
```

Edite `.env` e preencha as variáveis com os dados do seu PostgreSQL:

```dotenv
DB_HOST=seu-host-postgresql
DB_PORT=5432
DB_NAME=nome-do-banco
DB_USER=usuario-do-banco
DB_PASSWORD=sua-senha
DB_SSLMODE=require
ETL_API_KEY=
```

`ETL_API_KEY` pode ficar vazia para desenvolvimento local sem chave. Se for preenchida, configure o mesmo valor no ambiente do processo Java para que ele envie o cabeçalho `X-ETL-Key`. O Java não carrega automaticamente o `.env` deste módulo. Nunca compartilhe nem versione o `.env`; o arquivo `.env.example` é apenas um modelo.

## Executar no Windows

Pré-requisitos: Python e acesso de rede ao PostgreSQL. Os comandos abaixo são para o CMD, a partir da pasta `analytics-python`:

```cmd
py -m venv .venv
.\.venv\Scripts\activate.bat
python -m pip install -r requirements.txt
python -m uvicorn api:app --reload --host 127.0.0.1 --port 8000
```

Se o ambiente virtual já estiver criado, ative-o e execute apenas a instalação (quando necessária) e o comando do Uvicorn. Mantenha este terminal aberto enquanto usar o sistema. Reinicie o Uvicorn depois de alterar `.env`, pois a configuração é carregada na inicialização.

## Verificar o serviço

- `http://127.0.0.1:8000/saude` deve responder `{"status":"ok"}`.
- `http://127.0.0.1:8000/docs` abre a documentação interativa.
- A rota `POST /testar` executa limpeza e análise sem gravar no banco.
- A rota `POST /etl` é chamada pelo Java e grava o lote no PostgreSQL.

O healthcheck `/saude` confirma apenas que a API está ativa; ele não testa a conexão com o banco.

## Deploy

- **Serviço em produção (Render):** https://datavision-analytics-python.onrender.com
- **Healthcheck:** https://datavision-analytics-python.onrender.com/saude
- **Documentação interativa (Swagger):** https://datavision-analytics-python.onrender.com/docs
