# Frontend Vue

O frontend é a interface do CTI Insights. Nele o usuário autentica, seleciona uma planilha, revisa os dados e consulta o histórico de importações, o dashboard e os insights.

## O que esta parte faz

- Lê arquivos XLS, XLSX e CSV no navegador usando a biblioteca XLSX.
- Mantém os dados da sessão e do upload com Pinia.
- Envia linhas para a API Java usando Axios e o token JWT armazenado no navegador.
- Apresenta as telas de upload, dashboard, histórico, perfil e insights.

O frontend não acessa o PostgreSQL nem chama o serviço Python diretamente. O Java valida e encaminha os dados ao Python.

## Estrutura principal

```text
src/
├── components/  # Cabeçalho, rodapé e componentes reutilizáveis
├── layout/      # Estrutura compartilhada das páginas autenticadas
├── router/      # Rotas e proteção das telas privadas
├── services/    # Cliente Axios e comunicação com a API Java
├── stores/      # Estado de autenticação e de upload
└── views/       # Home, login, cadastro, upload, dashboard e insights
```

## Configuração da API

O cliente HTTP está em `src/services/api.js`. Por padrão, ele usa `http://localhost:8081`. Para apontar para outra URL, crie o arquivo `.env.local` na raiz de `frontend-vue`:

```dotenv
VITE_API_URL=http://localhost:8081
```

Depois de criar ou alterar `.env.local`, reinicie o Vite. Variáveis com prefixo `VITE_` ficam disponíveis no navegador; use-as somente para configurações públicas, nunca para senhas ou chaves secretas.

## Executar no Windows

Pré-requisito: Node.js com npm instalado. O backend Java deve estar ativo para login, upload e consulta de dados.

Abra um terminal CMD ou PowerShell na raiz do repositório e rode:

```cmd
cd frontend-vue
npm install
npm run dev
```

O Vite mostra no terminal o endereço local, normalmente `http://localhost:5173`. Para compilar a versão de produção, execute este comando na pasta `frontend-vue`:

```cmd
npm run build
```

Para autenticação, upload e dados reais, mantenha o backend Java ativo em `http://localhost:8081`; o processamento de uploads também depende da API Python em `http://localhost:8000`.

## Deploy

- **Aplicação em produção (Vercel):** https://datavision-insights.vercel.app/
- **Variável de ambiente na Vercel:** `VITE_API_URL=https://datavision-backend-java.onrender.com`
