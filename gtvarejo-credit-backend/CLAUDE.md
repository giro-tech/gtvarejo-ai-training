# CLAUDE.md — GTLab Backend (Java/Spring Boot + Python)

Projetos backend em **Java 21 + Spring Boot 3.x** e/ou **Python (FastAPI/Django)**.
Arquitetura em camadas obrigatória. TDD com cobertura mínima de **94% global e por arquivo**.

> Padrões detalhados em `.claude/rules/` — carregados automaticamente conforme contexto.

---

## Comandos Essenciais

### Java / Gradle
```bash
./gradlew build                                              # build completo
./gradlew test -x integrationTest                           # testes unitários
./gradlew test -x integrationTest jacocoTestReport --continue --info  # testes + coverage
./gradlew clean test -x integrationTest jacocoTestReport    # limpar antes de medir
./gradlew integrationTest -x test                           # só integração (requer Docker)
./gradlew spotlessApply                                      # formatar código
./gradlew bootRun                                            # rodar localmente
```

### Python
```bash
pytest --cov=src --cov-branch --cov-report=html --cov-report=xml --cov-report=term-missing --tb=short -v
pytest --cov=src --cov-fail-under=94                        # falha se < 94%
pytest tests/unit/ -v --tb=short                            # só unitários
python -m black src/                                        # formatar código
ruff check .                                                # lint
```

---

## Regras Invioláveis

- **Fluxo**: `RESOURCE → FACADE → CONTEXT → SERVICE → REPOSITORY`
- Services **NUNCA** chamam outros Services diretamente
- Controllers são finos: receber → delegar → responder
- **NUNCA** commitar ou fazer push automaticamente
- Coverage gate: **>= 94%** global E por arquivo (JaCoCo / pytest-cov)
- Endpoints REST sempre no **plural** (`/api/entities`)
- Sem `var` em Java — usar tipos explícitos
- Sem `@MockitoSettings(strictness = LENIENT)`
- Sem hardcode de secrets — usar `@ConfigurationProperties`
- Sem `System.out` — usar `@Slf4j`

---

## Build e Deployment

- **Java 21**, Spring Boot 3.5.3, Gradle com JaCoCo + Spotless
- **Deps**: Spring Web/JPA/Validation/Security, MySQL + Liquibase, Retrofit2 + OkHttp, MapStruct + Lombok, AWS SDK (S3, SQS)
- **Docker**: `openjdk:21-jdk-slim`, usuário não-root, healthcheck `/actuator/health`
- **Python**: FastAPI/Django, pytest + coverage, Black + Ruff

---

## Execução Paralela

Ao executar planos com múltiplas tarefas independentes, **sempre paralelizar**:
- Tool calls independentes: executar no mesmo bloco
- Leitura de múltiplos arquivos: simultânea
- Testes de classes diferentes: paralelos (arquivos distintos)
- **Não paralelizar**: tarefas com dependência de output, edições no mesmo arquivo

---

## Skills e Agents Disponíveis

| Skill | Descrição | Comando |
|-------|-----------|---------|
| `architecture-review` | Validação de arquitetura (camadas, API contract, data model) | `/architecture-review` |
| `code-review` | Review multi-perspectiva (bugs, segurança, SOLID, convenções) | `/code-review` |
| `feature-request` | Orquestrador: classify → architect → implement → test+review → release | `/feature-request` |
| `pr-review` | Review de PR + resolução de comentários | `/review-pr <number>` |
| `pre-release-check` | Checklist pré-merge: migrations, env vars, breaking changes, coverage | `/pre-release-check` |
| `security-check` | Auditoria: SQL injection, XSS, secrets, auth | `/security-check` |
| `validate-coverage-java` | JaCoCo >= 94% global + por arquivo | `/check-coverage` |
| `validate-coverage-python` | pytest-cov >= 94% statements + branches | `/check-coverage` |
| `diff-openapi` | Detectar breaking changes em specs OpenAPI | `/diff-openapi` |
| `analyze-retries` | Mapear schedulers, retries, async e anti-patterns | `/analyze-retries` |
| `analyze-impact` | Grafo de dependências e blast radius de mudanças | `/analyze-impact` |
| `onboard-domain` | Documentação de onboarding de um domínio/módulo | `/onboard-domain` |
| `create-skill` | Detecta padrões repetitivos e cria skills automaticamente | `/create-skill` |

| Agent | Descrição | Modelo |
|-------|-----------|--------|
| `gtlab-java-engineer` | Engenheiro Java/Spring Boot sênior com TDD + camadas GTLab | sonnet |
| `gtlab-python-engineer` | Engenheiro Python sênior com pytest + padrões GTLab | sonnet |

### Ring Plugin (skills genéricas disponíveis globalmente)

| Skill Ring | Descrição | Comando |
|------------|-----------|---------|
| `dev-cycle` | Ciclo de dev completo com 10 gates | `/dev-cycle` |
| `codereview` | Code review paralelo com 6 reviewers especializados | `/codereview` |
| `pre-release-check` | Validação pré-release (migrations, env vars, coverage) | `/pre-release-check` |
| `systematic-debugging` | Debug em 4 fases: investigação, padrões, hipóteses, fix | `/systematic-debugging` |
| `brainstorm` | Refinamento Socrático de ideias | `/brainstorm` |
| `explore-codebase` | Exploração autônoma em 2 fases | `/explore-codebase` |
| `write-plan` | Plano de implementação detalhado | `/write-plan` |
| `execute-plan` | Execução de plano com checkpoints | `/execute-plan` |
| `test-driven-development` | RED-GREEN-REFACTOR | `/test-driven-development` |
| `commit` | Commits atômicos com agrupamento inteligente | `/commit` |

> Agents genéricos (code-reviewer, release-manager, test-coverage, java-engineer, python-engineer) são fornecidos pelo plugin **Ring**.
