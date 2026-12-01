# Processamento Python (`analytics-python/`)

Serviço de ETL e análise estatística do **CTI Insights**. Recebe do backend Java as linhas validadas via HTTP, executa limpeza e padronização, calcula indicadores estatísticos, gera insights textuais e persiste os resultados no schema `etl` do PostgreSQL.

## Stack e URLs de produção

- **API e Servidor:** FastAPI, Uvicorn, Pydantic
- **Dados e Estatística:** pandas, NumPy, SciPy (`scipy.stats`)
- **Banco e Configuração:** SQLAlchemy, `psycopg[binary]`, `python-dotenv`
- **URL base em produção (Render):** https://datavision-analytics-python.onrender.com
- **Healthcheck:** https://datavision-analytics-python.onrender.com/saude
- **Documentação Swagger (`/docs`):** https://datavision-analytics-python.onrender.com/docs
- **Documentação ReDoc (`/redoc`):** https://datavision-analytics-python.onrender.com/redoc

> O módulo não recebe uploads diretamente do navegador. O backend Java autentica o usuário e chama `POST /etl` enviando o cabeçalho `X-ETL-Key`.

## Pipeline e processamento de lote

```mermaid
flowchart LR
    API["api.py (FastAPI: /saude, /etl)"] --> MAIN["main.py (processar_lote)"]
    MAIN --> LIMP["limpeza.py (tratar)"]
    LIMP --> ANA["analise.py (calcular)"]
    ANA --> INS["insights.py (gerar_insights)"]
    MAIN --> BANCO["banco.py (PostgreSQL / schema etl)"]
```

- **`api.py`**: expõe `GET /saude` e `POST /etl`, valida o payload com Pydantic (`Pedido`) e confere `ETL_API_KEY`.
- **`main.py`**: orquestra `processar_lote`, encadeando limpeza, análise e persistência.
- **`limpeza.py`**: padroniza colunas e valores, aplica regras de descarte e gera o relatório de qualidade.
- **`analise.py`**: calcula estatísticas descritivas, agrupamentos e correlações.
- **`insights.py`**: gera frases analíticas a partir dos indicadores calculados.
- **`banco.py`** e **`config.py`**: leem as credenciais do `.env` / ambiente e gravam o lote, clientes, contratos e estatísticas no Neon/PostgreSQL.

## Limpeza e padronização (`limpeza.py`)

### Regras e exemplos (antes → depois)

| Campo / Regra | Transformação aplicada | Exemplo (Antes → Depois) |
| --- | --- | --- |
| **Textos gerais** (`limpar_texto`) | Remove espaços nas pontas e colapsa espaços duplicados; vazio vira `None`. | `"  Alpha   Tech  "` → `"Alpha Tech"` |
| **Nomes e preposições** (`titulo`) | Capitaliza palavras mantendo partículas (`de`, `da`, `do`, `das`, `dos`, `e`) em minúsculo após a 1ª palavra. | `"JOAO DA SILVA"` → `"Joao da Silva"` |
| **Segmentos / sinônimos** (`padronizar_segmento`) | Mapeia abreviações e variações sem acento para o nome oficial (`ind`/`industrial` → `Indústria`, `com`/`comercio` → `Comércio`, `serv` → `Serviços`, `saude` → `Saúde`, `edu` → `Educação`, `tec`/`ti` → `Tecnologia`). | `"ti"` → `"Tecnologia"` / `"ind"` → `"Indústria"` |
| **Serviços** (`padronizar_servicos`) | Separa por `;`, normaliza nomes conhecidos (`Internet Dedicada`, `Link Empresarial`, `Firewall`, `Backup`, `MPLS`, `Cloud`) e remove duplicados. | `"cloud; firewall; cloud"` → `["Cloud", "Firewall"]` |
| **Valores monetários** (`parse_numero`) | Remove `R$`, espaços e separadores de milhar, convertendo formato BR/US para `float`. | `"R$ 1.850.000,50"` → `1850000.5` |
| **Datas** (`parse_data`) | Aceita `YYYY-MM-DD` (incluindo ISO) e `DD/MM/YYYY`, convertendo para `date` / `YYYY-MM`. | `"15/03/2025"` → `2025-03-15` |
| **Código, Nível e UF** | `codigo_cliente` e `nivel_cliente` em maiúsculo; `uf` aceita apenas 2 letras alfabéticas (senão `None`). | `"cli01"` → `"CLI01"` / `"sp"` → `"SP"` |

### Regras de descarte (`rejeitadas`)

Uma linha é descartada do processamento analítico (e registrada com motivo em `rejeitadas`) quando ocorre qualquer uma das condições:
1. Campo obrigatório vazio ou inválido (`codigo_cliente`, `nome_cliente`, `consultor`, `segmento`, `nivel_cliente`, `faturamento_anual`, `servicos_contratados`, `data_contratacao`).
2. `segmento` não reconhecido no dicionário de segmentos oficiais.
3. `nivel_cliente` fora de `{"A", "B", "C"}`.
4. `faturamento_anual` negativo (`< 0`).
5. `codigo_cliente` duplicado no mesmo lote (mantém a primeira ocorrência).

## Análise estatística (`analise.py`)

Sobre as linhas válidas, o módulo calcula indicadores gerais e segmentados (por segmento, nível, consultor, serviço e mês):

- **Tendência central:** média (`media`), mediana (`mediana`) e moda (`segmentoMaisFrequente`, `nivelMaisFrequente`, `servicoMaisContratado`).
- **Dispersão e amplitude:** desvio padrão amostral (`desvioPadrao` com `ddof=1`), mínimo (`minimo`), máximo (`maximo`) — que definem a amplitude dos valores — e coeficiente de variação (`coeficienteVariacao = desvio / média`).
- **Quartis:** 1º quartil (`q1`, percentil 25%) e 3º quartil (`q3`, percentil 75%).
- **Correlação:** Pearson (`r`, `p`) e Spearman (`rho`, `p`) entre quantidade de serviços contratados e faturamento anual.

## Configuração e execução local

Na pasta `analytics-python`, crie o `.env` a partir do modelo:

```cmd
if not exist .env copy .env.example .env
```

Preencha com os dados do PostgreSQL (Neon) e a chave `ETL_API_KEY` (que deve ser igual à configurada no Backend Java):

```dotenv
DB_HOST=seu-host-postgresql
DB_PORT=5432
DB_NAME=neondb
DB_USER=usuario-do-banco
DB_PASSWORD=sua-senha
DB_SSLMODE=require
ETL_API_KEY=
```

### Executar no Windows

```cmd
cd analytics-python
py -m venv .venv
.\.venv\Scripts\activate.bat
python -m pip install -r requirements.txt
python -m uvicorn api:app --reload --host 127.0.0.1 --port 8000
```

Para testar localmente:
- Healthcheck: `http://127.0.0.1:8000/saude` → `{"status":"ok"}`
- Swagger UI: `http://127.0.0.1:8000/docs`
- ReDoc: `http://127.0.0.1:8000/redoc`
