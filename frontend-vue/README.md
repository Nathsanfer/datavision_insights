# Frontend Vue (`frontend-vue/`)

Interface web (SPA) do **CTI Insights**, responsável pela experiência do usuário: autenticação, importação e pré-validação de planilhas no navegador, envio dos dados válidos ao backend e visualização de indicadores, gráficos e histórico.

## Stack e Deploy

- **Framework:** Vue 3 (Composition API) + Vite
- **Estado global:** Pinia
- **Roteamento:** Vue Router (`createWebHistory`, com guards de autenticação e `vercel.json` para rewrite SPA)
- **Cliente HTTP:** Axios (interceptors para injeção de JWT e tratamento de `401`)
- **Estilização:** Tailwind CSS
- **Gráficos e Planilhas:** Chart.js e SheetJS (`xlsx`)
- **URL em produção (Vercel):** https://datavision-insights.vercel.app/
- **Variável de ambiente (Vercel):** `VITE_API_URL=https://datavision-backend-java.onrender.com`

## Funções da camada

- **Login e cadastro:** autenticação de usuários e armazenamento do token JWT e sessão no navegador (`Login.vue`, `Register.vue`, `auth.js`).
- **Leitura e validação de planilhas (`.xlsx`, `.xls`, `.csv`):** leitura local no navegador via `xlsx`, identificação de inconsistências (nível `A`/`B`/`C`, faturamento positivo, consultor, nome da empresa e segmento) antes mesmo do envio (`Upload.vue`, `uploadStore.js`).
- **Envio das linhas válidas:** remessa apenas das linhas aprovadas para `POST /api/upload/validadas` no backend Java.
- **Dashboards e insights:** exibição de KPIs, gráficos em Chart.js, histórico de lotes e textos analíticos (`Dashboard.vue`, `Insights.vue`, `Historico.vue`, `GraficoChart.vue`).
- **Gestão de contas:** visualização e edição do perfil do usuário autenticado (`Profile.vue`).

### Por que o frontend não acessa o banco e por que validar no servidor também?

- **Sem acesso direto ao banco ou ao Python:** o navegador não possui credenciais do PostgreSQL nem da chave interna `ETL_API_KEY`; toda requisição passa pela API Java autenticada por JWT.
- **Validação no frontend = usabilidade, não segurança:** validar no navegador dá feedback instantâneo ao usuário sobre células vazias ou formatos incorretos sem gastar rede. Porém, qualquer dado enviado pelo navegador pode ser alterado (via DevTools, cURL, Postman), portanto **a validação no frontend nunca substitui a revalidação obrigatória no servidor** (*never trust the client*).

## Arquitetura e fluxo de dados

```mermaid
flowchart LR
    V["View (.vue)"] --> S["Store (Pinia)"]
    S --> SV["Service (src/services/api.js)"]
    SV -- "Axios + Bearer JWT" --> API["Backend Java (/api/...)"]
```

### Princípios aplicados

- **Separação de responsabilidades:** Views cuidam apenas da interface e interação; Stores (`Pinia`) concentram regras de estado e parsing; `services/api.js` centraliza configuração HTTP, baseURL e interceptors JWT.
- **Componentização:** elementos reutilizáveis de layout e visualização ficam isolados em `src/components/` e `src/layout/`.
- **Estado centralizado:** sessão do usuário (`auth.js`) e estado do upload/planilha (`uploadStore.js`) são compartilhados entre múltiplas telas sem prop drilling.

## Estrutura de `src/`

```text
src/
├── assets/         # Imagens e ícones estáticos
├── components/     # Header, Footer, TopBar e GraficoChart (Chart.js)
├── layout/         # AppLayout.vue (estrutura das páginas autenticadas)
├── router/         # index.js (rotas públicas/privadas e navigation guards)
├── services/       # api.js (instância Axios + interceptors JWT)
├── stores/         # auth.js e uploadStore.js (Pinia)
├── views/          # Home, Login, Register, Dashboard, Upload, Insights, Historico, Profile
├── App.vue         # Componente raiz
├── main.js         # Bootstrap da aplicação Vue + Pinia + Router
└── tailwind.css    # Entrada do Tailwind CSS
```

### Mapa de arquivos por domínio

| Domínio | Arquivos principais |
| --- | --- |
| **Autenticação e Conta** | `src/views/Login.vue`, `src/views/Register.vue`, `src/views/Profile.vue`, `src/stores/auth.js` |
| **Upload e Planilhas** | `src/views/Upload.vue`, `src/stores/uploadStore.js` |
| **Dashboard, Insights e Histórico** | `src/views/Dashboard.vue`, `src/views/Insights.vue`, `src/views/Historico.vue`, `src/components/GraficoChart.vue` |
| **Layout e Navegação** | `src/layout/AppLayout.vue`, `src/components/Header.vue`, `src/components/TopBar.vue`, `src/components/Footer.vue`, `src/router/index.js` |
| **Comunicação HTTP** | `src/services/api.js` |

## Configuração local

O cliente HTTP em `src/services/api.js` usa `import.meta.env.VITE_API_URL || 'http://localhost:8081'`. Para apontar para outra URL localmente, crie `frontend-vue/.env.local`:

```dotenv
VITE_API_URL=http://localhost:8081
```

> Variáveis `VITE_` são embutidas no bundle do navegador — nunca coloque senhas ou segredos nelas.

### Executar no Windows

```cmd
cd frontend-vue
npm install
npm run dev
```

A aplicação ficará disponível em `http://localhost:5173`. Para gerar o build de produção:

```cmd
npm run build
```
