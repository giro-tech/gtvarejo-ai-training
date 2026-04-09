Implemente uma API REST proxy em Spring Boot que recebe requests do frontend e repassa para o simulador de credito externo (loan-simulator rodando na porta 8083).

## Contexto
- Projeto Spring Boot 3 com Gradle, ja inicializado com JHipster Lite
- O proxy recebe a requisicao do frontend, chama a API externa e retorna o resultado
- CORS habilitado para **qualquer origem em localhost** (qualquer porta): `http://localhost:*` e `http://127.0.0.1:*` — `localhost` e `127.0.0.1` sao origens diferentes no navegador
- Pacote base: `tech.giro.gtvarejo.credit`

## Contrato da API externa (OpenAPI)

Ver arquivo @docs/openapi/openapi-loan-simulator-integration.yaml

## Endpoints a implementar

| Metodo | Path | Descricao |
|--------|------|-----------|
| POST | `/api/credit-simulations/simulate` | Simulacao por valor do emprestimo |
| POST | `/api/credit-simulations/simulate-by-installment` | Simulacao reversa por valor da parcela |

## API Externa (Loan Simulator)

Base URL: `http://localhost:8083`

### Autenticacao

A API externa usa **header `X-API-Key`** (NAO Bearer token):

```
X-API-Key: changeme
Organization-Key: default
```

### Endpoints externos

| Metodo | Path externo |
|--------|--------------|
| POST | `/api/simulations/simulate` |
| POST | `/api/simulations/simulate-by-installment` |

### Campos do request externo (nomes EXATOS da API)

**Fonte de verdade para estrutura, tipos e enums:** extrair de `@docs/openapi/openapi-loan-simulator-integration.yaml`:

- `components.schemas.LoanSimulationRequest` + `$ref` recursivos (`CalculationSettings`, `FinancingSettings`, `PersonType`, `IofRateType`, etc.)
- Simulacao reversa: `components.schemas.ReverseSimulationRequest` (usa `targetInstallmentAmount` no lugar de `loanAmount`)

Se o OpenAPI estiver incompleto em relacao ao servico real, alinhar o YAML antes de gerar DTOs; campos injetados apenas pelo proxy (nao vindos do frontend) estao na secao **Valores fixos do backend** abaixo.

## Valores fixos do backend (NAO vem do frontend)

O frontend envia **apenas** parcelas + valor desejado (ver secao seguinte). O ApiClient monta o payload externo e aplica tudo abaixo antes da chamada HTTP.

| Campo | Valor | Origem | Descricao |
|-------|-------|--------|-----------|
| `sourceKey` | `gtvarejo` | `@ConfigurationProperties` | Identificador da fonte |
| `effectiveCostMethod` | `RATE_FORMULA` | `@ConfigurationProperties` | Metodo de custo efetivo |
| `graceInterestMethod` | `SIMPLE_INTEREST` | `@ConfigurationProperties` | Metodo de juros de carencia |
| `loanDate` | Data atual | ApiClient (`LocalDate.now` ou timezone configurado) | Data de contratacao da simulacao |
| `loanMonthlyTax` | `0.04` | Constante no ApiClient | Taxa mensal fixa de 4% em forma decimal |
| `personType` | `INDIVIDUAL` | Constante no ApiClient | Sempre pessoa fisica |
| `iofRateType` | `INDIVIDUAL` | Constante no ApiClient | IOF para pessoa fisica |
| `fareAmount` | `0` | Constante no ApiClient | Tarifa fixa |
| `firstInstallmentDueDate` | `loanDate + 30 dias` | Calculado no ApiClient | D+30 a partir da data do emprestimo |
| `calculation` | Ver enums abaixo | Constante no ApiClient (ou config) | Settings de calculo padrao do produto |
| `financing` | Ver enums abaixo | Constante no ApiClient (ou config) | Settings de financiamento padrao do produto |

Defaults de `calculation`: `termDaysCalculation` = `CONTINUOUS_DAYS`, `graceCalculation` = `NO_GRACE`, `limitIofCalculation` = `CLOSED_YEAR_365_DAYS`, `amortizationMethod` = `PRICE`.

Defaults de `financing`: `iofFinancing` = `IOF_FINANCED`, `fareFinancing` = `FARE_FINANCED`.

O ApiClient deve declarar constantes:

```java
private static final BigDecimal FIXED_MONTHLY_TAX = new BigDecimal("0.04");
private static final PersonType FIXED_PERSON_TYPE = PersonType.INDIVIDUAL;
private static final IofRateType FIXED_IOF_RATE_TYPE = IofRateType.INDIVIDUAL;
```

### O que o frontend envia (APENAS)

| Campo | Tipo | Descricao |
|-------|------|-----------|
| `numberOfInstallments` | Integer (1-99) | Quantidade de parcelas |
| `loanAmount` | BigDecimal | Valor do emprestimo desejado (somente `POST /api/credit-simulations/simulate`) |
| `targetInstallmentAmount` | BigDecimal | Valor da parcela desejado (somente `POST /api/credit-simulations/simulate-by-installment`) |

Cada endpoint usa **um** dos dois campos de valor, nunca os dois. Demais campos do contrato externo sao definidos pelo proxy (secao **Valores fixos do backend**).

### Nota sobre valores na resposta

A API externa retorna `loanMonthlyTax` na resposta como valor decimal (ex: `0.019900000000000`). Esse valor **NAO e porcentagem** — para exibir como %, multiplicar por 100 (ex: `0.0199 * 100 = 1.99%`).

## Variaveis da Simulacao (application.yml)

```yaml
loan-simulator:
  api:
    enabled: ${LOAN_SIMULATOR_ENABLED:true}
    base-url: ${LOAN_SIMULATOR_BASE_URL:http://localhost:8083}
    api-key: ${LOAN_SIMULATOR_API_KEY:changeme}
    organization-key: ${LOAN_SIMULATOR_ORGANIZATION_KEY:default}
    source-key: ${LOAN_SIMULATOR_SOURCE_KEY:gtvarejo}
    effective-cost-method: ${LOAN_SIMULATOR_EFFECTIVE_COST_METHOD:RATE_FORMULA}
    grace-interest-method: ${LOAN_SIMULATOR_GRACE_INTEREST_METHOD:SIMPLE_INTEREST}
    timeout:
      connect: ${LOAN_SIMULATOR_TIMEOUT_CONNECT:PT5S}
      read: ${LOAN_SIMULATOR_TIMEOUT_READ:PT30S}
      write: ${LOAN_SIMULATOR_TIMEOUT_WRITE:PT10S}
    connection-pool:
      max-idle: ${LOAN_SIMULATOR_POOL_MAX_IDLE:5}
      keep-alive: ${LOAN_SIMULATOR_POOL_KEEP_ALIVE:PT2M}
application:
  cors:
    allowed-origin-patterns:
      - "http://localhost:*"
      - "http://127.0.0.1:*"
    allowed-methods: GET,POST,PUT,DELETE,OPTIONS
    allowed-headers: "*"
    allow-credentials: true
    max-age: 1800
```

Implementacao: no `WebFluxConfigurer`, usar `allowedOriginPatterns(...)` com os valores acima (padroes Spring CORS), **nao** lista fixa apenas para `:5173`. Alternativa aceitavel: `allowedOrigins` com lista explicita incluindo `http://localhost:5173` e `http://127.0.0.1:5173` se nao usar patterns.

## Requisitos tecnicos

- Usar WebClient (spring-boot-starter-webflux) para chamadas HTTP, NAO Retrofit
- Java Records para DTOs, NAO Lombok classes
- Sem comentarios no codigo
- Error handling: retornar 502 se a API externa falhar (ProblemDetail RFC 7807)
- DTOs externos separados dos DTOs do frontend (mapeamento no ApiClient)
- Headers no WebClient: `Content-Type: application/json`, `Accept: application/json`, `X-API-Key: {apiKey}`, `Organization-Key: {orgKey}`
- Testes unitarios para todas as classes criadas
- Coverage gate: **>= 94%** global E por arquivo (JaCoCo)
- Rodar: `./gradlew test -x integrationTest jacocoTestReport --continue --info`

## Seguranca e CORS

### Autenticacao

- Os endpoints do proxy **NAO tem autenticacao** — sao publicos (permitAll)
- **NAO adicionar Spring Security** ou, se ja presente, configurar todos os endpoints como permitAll
- Nao ha JWT, API Key ou qualquer auth do lado do proxy para o frontend
- A unica autenticacao existente e do proxy para a API externa (X-API-Key no WebClient)

### CORS

- CORS liberado para **desenvolvimento local em qualquer porta**: padroes `http://localhost:*` e `http://127.0.0.1:*` (Vite, outro dev server ou porta diferente de 5173)
- Configurar via `WebFluxConfigurer` (NAO `WebMvcConfigurer` — projeto usa WebFlux); usar `allowedOriginPatterns` conforme `application.yml` acima
- Com `allowCredentials: true`, nao usar `Access-Control-Allow-Origin: *`; os patterns acima sao validos
- Verificar que o preflight (OPTIONS) retorna 200 com os headers corretos (o valor de `Access-Control-Allow-Origin` deve espelhar o header `Origin` da requisicao quando ela for permitida)
  - `Access-Control-Allow-Methods: GET,POST,PUT,DELETE,OPTIONS`
  - `Access-Control-Allow-Headers: *`
  - `Access-Control-Allow-Credentials: true`
- Testar preflight com origens diferentes, por exemplo:
  - `curl -X OPTIONS http://localhost:8080/api/credit-simulations/simulate -H "Origin: http://localhost:5173" -H "Access-Control-Request-Method: POST" -v`
  - `curl -X OPTIONS http://localhost:8080/api/credit-simulations/simulate -H "Origin: http://127.0.0.1:3000" -H "Access-Control-Request-Method: POST" -v`

## Entrega final — handoff para o frontend

Ao concluir a implementacao do proxy, gerar o arquivo `../docs/prompts/frontend/api-integration.md` com:

1. **Endpoints disponiveis**: simulate e simulate-by-installment, metodos, paths, descricao
2. **TypeScript interfaces** para request e response
3. **Nota explicita**: `loanMonthlyTax`, `personType`, `iofRateType`, `loanDate`, `fareAmount`, `calculation`, `financing` NAO vao no request do frontend (proxy aplica)
4. **Nota explicita**: valores de taxa na resposta sao decimais, NAO porcentagem (ex: `0.0199` = 1.99%, multiplicar por 100 para exibir)
5. **Defaults de produto** aplicados pelo backend para `calculation` e `financing` (documentar valores)
6. **Exemplos de cURL** prontos para testar ambos os endpoints
7. **Tipos na resposta** (e se fizer sentido, tipos aninhados retornados pela API externa via proxy)
8. **Tabela de error codes** (400, 502, 500) com formato ProblemDetail (RFC 7807)

Esse arquivo deve permitir integrar o frontend sem precisar ler o codigo Java ou o OpenAPI da API externa.

## Gere tambem o CLAUDE.md

Gere o CLAUDE.md com as regras iniciais do projeto (ver template abaixo). Inclua comandos, regras inviolaveis, build, skills e agents disponiveis.
