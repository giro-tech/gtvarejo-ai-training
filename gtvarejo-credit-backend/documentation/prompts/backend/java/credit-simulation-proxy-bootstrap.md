---
title: "Bootstrap API REST Proxy — Credit Simulation (Loan Simulator)"
file_name: "credit-simulation-proxy-bootstrap.md"
folder: "prompts/backend/java/"
version: 1.0.0
author: "AI-Generated"
created_at: "2026-04-09"
last_updated: "2026-04-09"
tags: [spring-boot, webflux, proxy, credit-simulation, webclient, java-records, cors, jacoco]
compatible_models: [claude-opus-4]
status: active
---

# Context and documentation

**Objective:** Implementar uma API REST proxy em Spring Boot WebFlux que recebe requests simplificados do frontend (parcelas + valor) e repassa para o simulador de credito externo (loan-simulator), enriquecendo o payload com valores fixos e configuraveis.

**Prerequisites:**
- Projeto Spring Boot 4.x com Gradle, inicializado com JHipster Lite
- `spring-boot-starter-webflux` e `spring-boot-starter-validation` no classpath
- OpenAPI spec da API externa em `docs/openapi/openapi-loan-simulator-integration.yaml`
- Loan Simulator rodando em `http://localhost:8083`
- Java 21, JaCoCo para coverage

**Changelog:**
| Version | Date | Author | Description |
|---------|------|--------|-------------|
| 1.0.0 | 2026-04-09 | AI-Generated | Initial version — bootstrap completo do proxy com 99.62% coverage |

---

# System role

Engenheiro Java senior especializado em Spring Boot WebFlux. Implementa APIs REST reativas com arquitetura em camadas simplificada (Resource -> Facade -> ApiClient), sem camadas vazias. Prioriza Java Records, Bean Validation, e testes com coverage >= 94%.

# Context and constraints

## Arquitetura

Fluxo simplificado para proxy (sem DB):
```
RESOURCE -> FACADE -> ApiClient (external)
```

- **Resource**: Controller fino, recebe DTO do frontend, delega para Facade, retorna `Mono<ResponseEntity<T>>`
- **Facade**: Enriquece request com valores fixos + `@ConfigurationProperties`, chama ApiClient, mapeia response
- **ApiClient**: Wrapper do `WebClient` com headers `X-API-Key` e `Organization-Key` para a API externa

## Estrutura de pacotes

```
src/main/java/tech/giro/gtvarejo/
├── credit/
│   ├── domain/
│   │   ├── dto/                    # Frontend DTOs (Records com Bean Validation)
│   │   ├── enums/                  # 8 enums do dominio de credito
│   │   └── facade/                 # CreditSimulationFacade (enriquecimento + mapeamento)
│   ├── infrastructure/
│   │   ├── primary/                # CreditSimulationResource (@RestController)
│   │   ├── external/loansimulator/ # LoanSimulatorApiClient + DTOs externos + config
│   │   └── config/                 # CorsConfig (WebFluxConfigurer)
│   └── shared/
│       ├── config/                 # LoanSimulatorProperties, CorsProperties
│       └── exception/              # GlobalExceptionHandler (ProblemDetail RFC 7807)
```

## Endpoints implementados

| Metodo | Path | Descricao |
|--------|------|-----------|
| POST | `/api/credit-simulations/simulate` | Simulacao por valor do emprestimo |
| POST | `/api/credit-simulations/simulate-by-installment` | Simulacao reversa por valor da parcela |

## Valores fixos injetados pelo Facade

O frontend envia APENAS `numberOfInstallments` + `loanAmount` (ou `targetInstallmentAmount`). O Facade enriquece com:

| Campo | Valor | Origem |
|-------|-------|--------|
| `loanDate` | `LocalDate.now()` | Calculado |
| `firstInstallmentDueDate` | `loanDate + 30 dias` | Calculado |
| `loanMonthlyTax` | `0.04` | Constante |
| `personType` | `INDIVIDUAL` | Constante |
| `iofRateType` | `INDIVIDUAL` | Constante |
| `fareAmount` | `0` | Constante |
| `sourceKey` | `gtvarejo` | `@ConfigurationProperties` |
| `effectiveCostMethod` | `RATE_FORMULA` | `@ConfigurationProperties` |
| `graceInterestMethod` | `SIMPLE_INTEREST` | `@ConfigurationProperties` |
| `calculation` | CONTINUOUS_DAYS, NO_GRACE, CLOSED_YEAR_365_DAYS, PRICE | Constante |
| `financing` | IOF_FINANCED, FARE_FINANCED | Constante |

## Do

- Java Records para TODOS os DTOs (request, response, config properties)
- `WebClient` (WebFlux) para chamadas HTTP externas
- `WebFluxConfigurer` para CORS (NAO `WebMvcConfigurer`)
- `@ConfigurationProperties` com records para config externalizada
- `@ConfigurationPropertiesScan` no Application class
- `Mono<ResponseEntity<T>>` nos controllers
- `StepVerifier` para testes de Mono
- `MockWebServer` (OkHttp) para testes do ApiClient
- `@WebFluxTest` + `WebTestClient` para testes de Resource
- `ArgumentCaptor` no teste do Facade para verificar campos enriquecidos
- ProblemDetail (RFC 7807) para todas as respostas de erro
- DTOs separados: frontend vs external API
- Bean Validation (`@NotNull`, `@Min`, `@Max`, `@DecimalMin`) nos request DTOs do frontend
- application.yml com env vars e defaults
- Coverage >= 94% global E por arquivo (JaCoCo)

## Do not

- NAO usar `var` — tipos explicitos sempre
- NAO usar Lombok — apenas Java Records
- NAO usar Retrofit — apenas WebClient
- NAO usar `WebMvcConfigurer` — projeto e WebFlux
- NAO adicionar Spring Security — endpoints publicos
- NAO adicionar comentarios no codigo
- NAO usar `@MockitoSettings(strictness = LENIENT)`
- NAO usar `@BeforeEach` com setup global de mocks
- NAO usar `@MockBean` — usar `@MockitoBean` (Spring Boot 4.x)
- NAO fazer `.block()` — manter reativo com Mono
- NAO misturar DTOs do frontend com DTOs da API externa
- NAO hardcodar secrets — usar `@ConfigurationProperties` com env vars

# Expected output format

## Artefatos produzidos

1. **Codigo Java**: ~30 arquivos (records, enums, config, facade, resource, client, exceptions)
2. **Testes unitarios**: ~12 arquivos cobrindo todas as classes
3. **application.yml**: Configuracao completa com env vars
4. **api-integration.md**: Handoff para frontend com TypeScript interfaces, cURL examples, error codes
5. **Coverage**: >= 94% global e por arquivo (verificado com JaCoCo)

## Comando de verificacao

```bash
./gradlew clean test jacocoTestReport --no-build-cache --rerun-tasks
```

# Input data

## Dados fornecidos pelo usuario

- Prompt de bootstrap em `docs/prompts/backend/bootstrap.md`
- OpenAPI spec em `docs/openapi/openapi-loan-simulator-integration.yaml`
- Projeto Spring Boot 4.0.5 vazio (apenas Application class)
- Pacote base: `tech.giro.gtvarejo.credit`
- API externa: `http://localhost:8083` com autenticacao `X-API-Key`

## Decisoes tomadas durante a implementacao

1. **Remocao do starter webmvc**: O projeto tinha ambos webflux e webmvc. Removido webmvc para que WebFlux seja o runtime padrao (Netty), habilitando `WebFluxConfigurer` para CORS
2. **Arquitetura simplificada**: Sem Context/Service/Repository (seriam camadas vazias para um proxy)
3. **Constantes no Facade**: `FIXED_MONTHLY_TAX`, `FIXED_PERSON_TYPE`, `FIXED_IOF_RATE_TYPE` como `static final` no Facade (nao no ApiClient, contrario ao prompt original — Facade e a camada de enriquecimento)
4. **Handoff antecipado**: `api-integration.md` gerado antes do coverage gate (a pedido do usuario)
5. **Sem task integrationTest**: O projeto nao tem essa task Gradle separada, testes rodam com `./gradlew test`
