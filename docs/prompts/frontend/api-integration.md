# API de Simulacao de Credito — Integracao Frontend

Base URL: `http://localhost:8080`

---

## Endpoints

### 1. Simulacao por valor do emprestimo

```
POST /api/credit-simulations/simulate
Content-Type: application/json
```

### 2. Simulacao reversa por valor da parcela

```
POST /api/credit-simulations/simulate-by-installment
Content-Type: application/json
```

Ambos os endpoints sao **publicos** (sem autenticacao).

---

## O que o frontend envia

O frontend envia **apenas** os campos abaixo. Todos os demais campos do contrato externo (taxa, tipo de pessoa, IOF, datas, configuracoes de calculo/financiamento) sao aplicados automaticamente pelo backend.

### Simulate

| Campo | Tipo | Obrigatorio | Restricoes |
|-------|------|-------------|------------|
| `numberOfInstallments` | number (inteiro) | sim | min: 1, max: 99 |
| `loanAmount` | number (decimal) | sim | min: 0.01 |

### Simulate by Installment

| Campo | Tipo | Obrigatorio | Restricoes |
|-------|------|-------------|------------|
| `numberOfInstallments` | number (inteiro) | sim | min: 1, max: 99 |
| `targetInstallmentAmount` | number (decimal) | sim | min: 0.01 |

---

## Campos que o frontend NAO envia

Os seguintes campos sao injetados automaticamente pelo backend proxy:

| Campo | Valor aplicado | Descricao |
|-------|----------------|-----------|
| `loanDate` | Data atual (server) | Data de contratacao |
| `firstInstallmentDueDate` | loanDate + 30 dias | Vencimento da 1a parcela |
| `loanMonthlyTax` | 0.04 (4%) | Taxa mensal fixa |
| `personType` | INDIVIDUAL | Sempre pessoa fisica |
| `iofRateType` | INDIVIDUAL | IOF para pessoa fisica |
| `fareAmount` | 0 | Sem tarifa |
| `sourceKey` | gtvarejo | Identificador da fonte |
| `effectiveCostMethod` | RATE_FORMULA | Metodo de custo efetivo |
| `graceInterestMethod` | SIMPLE_INTEREST | Metodo de juros de carencia |

### Defaults de calculo (calculation)

| Campo | Valor |
|-------|-------|
| `termDaysCalculation` | CONTINUOUS_DAYS |
| `graceCalculation` | NO_GRACE |
| `limitIofCalculation` | CLOSED_YEAR_365_DAYS |
| `amortizationMethod` | PRICE |

### Defaults de financiamento (financing)

| Campo | Valor |
|-------|-------|
| `iofFinancing` | IOF_FINANCED |
| `fareFinancing` | FARE_FINANCED |

---

## TypeScript Interfaces

### Request

```typescript
interface SimulationRequest {
  numberOfInstallments: number; // 1-99
  loanAmount: number;           // >= 0.01
}

interface ReverseSimulationRequest {
  numberOfInstallments: number;        // 1-99
  targetInstallmentAmount: number;     // >= 0.01
}
```

### Response — Simulacao direta

```typescript
interface SimulationResponse {
  integrationReference: string;
  numberOfInstallments: number;
  loanDate: string;                    // "YYYY-MM-DD"
  firstInstallmentDueDate: string;     // "YYYY-MM-DD"
  lastInstallmentDueDate: string;      // "YYYY-MM-DD"
  loanMonthlyTax: number;             // decimal, NAO porcentagem (ex: 0.0199 = 1.99%)
  loanYearlyTax: number;              // decimal, NAO porcentagem
  fareAmount: number;
  iofAmount: number;
  loanAmount: number;
  firstInstallmentAmount: number;
  taxesAmount: number;
  disbursementAmount: number;
  financedAmount: number;
  debitAmount: number;
  effectiveMonthlyCost: number;        // CET mensal (decimal)
  effectiveYearlyCost: number;         // CET anual (decimal)
  dailyIof: number;
  additionalIof: number;
  limitTaxableIofAmount: number | null;
  installments: SimulationInstallment[];
}

interface SimulationInstallment {
  installmentNumber: number;
  termDays: number;
  dueDate: string;                     // "YYYY-MM-DD"
  installmentAmount: number;
  taxAmount: number;
  outstandingBalance: number;
  amortizedCapital: number;
  iofAmount: number;
  dailyIofAmount: number;
  additionalIofAmount: number;
}
```

### Response — Simulacao reversa

```typescript
interface ReverseSimulationResponse {
  loanAmount: number;                  // Valor do emprestimo calculado
  targetInstallmentAmount: number;     // Valor da parcela solicitado
  actualInstallmentAmount: number;     // Valor real da 1a parcela apos simulacao
  convergenceDelta: number;            // |actual - target|
  iterations: number;                  // Iteracoes do algoritmo
  converged: boolean;                  // Se convergiu dentro da tolerancia
  simulation: SimulationResponse;      // Simulacao completa (mesma estrutura acima)
}
```

---

## Valores de taxa na resposta sao DECIMAIS, nao porcentagem

A API retorna `loanMonthlyTax` como valor decimal. Para exibir como porcentagem:

```typescript
const taxPercent = response.loanMonthlyTax * 100;
// 0.0199 * 100 = 1.99%
```

O mesmo vale para `loanYearlyTax`, `effectiveMonthlyCost`, `effectiveYearlyCost`.

---

## Exemplos cURL

### Simulacao por valor do emprestimo

```bash
curl -X POST http://localhost:8080/api/credit-simulations/simulate \
  -H "Content-Type: application/json" \
  -d '{
    "numberOfInstallments": 12,
    "loanAmount": 10000.00
  }'
```

### Simulacao reversa por valor da parcela

```bash
curl -X POST http://localhost:8080/api/credit-simulations/simulate-by-installment \
  -H "Content-Type: application/json" \
  -d '{
    "numberOfInstallments": 12,
    "targetInstallmentAmount": 1000.00
  }'
```

---

## Error Codes

Todas as respostas de erro seguem o formato **ProblemDetail (RFC 7807)**:

```typescript
interface ProblemDetail {
  type: string;         // URI do tipo de erro
  title: string;        // Titulo legivel
  status: number;       // HTTP status code
  detail: string;       // Descricao do erro
  instance?: string;
  timestamp: string;    // ISO 8601
  errors?: Record<string, string>;  // Apenas em erros de validacao (400)
}
```

| Status | Titulo | Quando |
|--------|--------|--------|
| 400 | Validation Error | Campos invalidos no request (ex: `numberOfInstallments` > 99, `loanAmount` ausente). Campo `errors` contem os detalhes por campo. |
| 502 | External API Error | O simulador externo retornou erro ou esta indisponivel. |
| 500 | Internal Server Error | Erro inesperado no proxy. |

### Exemplo de erro 400

```json
{
  "type": "about:blank",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed",
  "timestamp": "2026-04-09T12:00:00Z",
  "errors": {
    "numberOfInstallments": "must be less than or equal to 99",
    "loanAmount": "must not be null"
  }
}
```

### Exemplo de erro 502

```json
{
  "type": "about:blank",
  "title": "External API Error",
  "status": 502,
  "detail": "External API returned error: 422 UNPROCESSABLE_ENTITY",
  "timestamp": "2026-04-09T12:00:00Z",
  "statusCode": 422
}
```
