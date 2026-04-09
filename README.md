# GT Varejo AI Training

Repositorio utilizado em um **treinamento ao vivo de Vibe Coding**, demonstrando a construcao de um backend e frontend do zero com auxilio de IA.

## O que foi construido

Uma **landing page com simulador de credito pessoal** para a empresa ficticia "GT Varejo":

- **Backend** (`gtvarejo-credit-backend/`) — API REST proxy em Java 21 + Spring Boot 3 que recebe requests do frontend e repassa para um simulador de credito externo (loan-simulator).
- **Frontend** (`gtvarejo-credit-frontend/`) — Landing page institucional com simulador embutido em React + TypeScript + Vite.

### Funcionalidades

- Simulacao por **valor do emprestimo**: o usuario informa quanto quer financiar e em quantas parcelas
- Simulacao por **valor da parcela**: o usuario informa quanto pode pagar por mes e o sistema calcula o valor do emprestimo
- Cronograma completo de parcelas com amortizacao, juros e saldo devedor
- Landing page responsiva com FAQ, cards de vantagens e CTAs

## Stack

| Camada | Tecnologias |
|--------|-------------|
| Backend | Java 21, Spring Boot 3.5, WebClient, Gradle |
| Frontend | React 18, TypeScript, Vite |
| API externa | Loan Simulator (porta 8083) |

## Como rodar

### Backend

```bash
cd gtvarejo-credit-backend
./gradlew bootRun
```

A API sobe na porta **8080**. Requer o loan-simulator rodando na porta 8083.

### Frontend

```bash
cd gtvarejo-credit-frontend
npm install
npm run dev
```

O frontend sobe na porta **5173** e se conecta ao backend em `localhost:8080`.

## Endpoints da API

| Metodo | Path | Descricao |
|--------|------|-----------|
| POST | `/api/credit-simulations/simulate` | Simulacao por valor do emprestimo |
| POST | `/api/credit-simulations/simulate-by-installment` | Simulacao reversa por valor da parcela |

Ambos os endpoints sao publicos (sem autenticacao). Documentacao completa dos contratos em `docs/prompts/frontend/api-integration.md`.

## Estrutura do repositorio

```
.
├── docs/
│   ├── openapi/                    # OpenAPI spec da API externa
│   └── prompts/                    # Prompts utilizados no treinamento
│       ├── backend/bootstrap.md    # Prompt para gerar o backend
│       └── frontend/
│           ├── bootstrap.md        # Prompt para gerar o frontend
│           └── api-integration.md  # Contrato de integracao frontend-backend
├── gtvarejo-credit-backend/        # Spring Boot proxy API
│   ├── src/main/java/              # Codigo fonte
│   ├── src/test/java/              # Testes unitarios
│   └── build.gradle.kts
├── gtvarejo-credit-frontend/       # React + Vite
│   ├── src/components/             # Componentes React
│   ├── src/hooks/                  # Custom hooks
│   └── package.json
└── comandos.md                     # Comandos usados para inicializar os projetos
```

## Sobre o treinamento

Os prompts utilizados para gerar o codigo estao em `docs/prompts/`. Eles demonstram como estruturar instrucoes para que a IA gere codigo de qualidade seguindo padroes arquiteturais definidos (camadas, DTOs, error handling, testes).
