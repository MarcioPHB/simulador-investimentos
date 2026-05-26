# Simulador de Financiamentos — API

API REST para simulação de financiamentos com cálculo de **juros compostos**, persistência em H2 embutido e cobertura de testes ≥ 80% via JaCoCo + extensão nativa do Quarkus.

---

## Pré-requisitos

| Ferramenta | Versão     | Verificar com   |
|------------|------------|-----------------|
| Java (JDK) | 25         | `java -version` |
| Maven      | via wrapper| incluído no ZIP |

> **Sem Docker. Sem scripts SQL. 100% nativo.**

---

## Compilar

```bash
# Windows
.\mvnw.cmd clean package -DskipTests

# Linux / macOS
./mvnw clean package -DskipTests
```

---

## Executar testes + relatório de cobertura

```bash
# Windows
.\mvnw.cmd clean verify

# Linux / macOS
./mvnw clean verify
```

Este comando:
1. Compila o código em Java 25
2. Sobe o servidor Quarkus de testes
3. Executa os 23 testes (12 de integração HTTP + 11 de serviço)
4. Coleta cobertura via extensão `quarkus-jacoco`
5. Gera relatório em `target/site/jacoco/index.html`
6. Falha o build se cobertura < 80%

---

## Iniciar a aplicação

```bash
# Windows
.\mvnw.cmd quarkus:dev

# Linux / macOS
./mvnw quarkus:dev
```

Acesse: `http://localhost:8080`

---

## Endpoints

| Método | Rota                | Descrição                        | Status    |
|--------|---------------------|----------------------------------|-----------|
| POST   | `/simulations`      | Cria e persiste uma simulação    | 201 / 400 |
| GET    | `/simulations/{id}` | Consulta simulação pelo UUID     | 200 / 404 |

### Swagger UI
```
http://localhost:8080/q/swagger-ui
```

### OpenAPI
```
http://localhost:8080/openapi
```

---

## Exemplo de uso

```bash
curl -s -X POST http://localhost:8080/simulations \
  -H "Content-Type: application/json" \
  -d '{"valorInicial": 1000.00, "taxaJurosMensal": 1.5, "prazoMeses": 12}'
```

**Resposta 201:**
```json
{
  "id": "uuid-gerado",
  "valorInicial": 1000.00,
  "taxaJurosMensal": 1.5,
  "prazoMeses": 12,
  "valorTotalFinal": 1195.62,
  "valorTotalJuros": 195.62,
  "steps": [
    {"mes": 1, "saldoInicial": 1000.00, "juros": 15.00, "saldoFinal": 1015.00},
    {"mes": 2, "saldoInicial": 1015.00, "juros": 15.23, "saldoFinal": 1030.23}
  ]
}
```

---

## Estrutura

```
src/
├── main/java/com/caixaverso/
│   ├── model/
│   │   ├── Simulation.java           # Entidade JPA principal
│   │   └── CalculationStep.java      # Passo mensal da memória de cálculo
│   ├── service/
│   │   └── SimulationService.java    # Regras de negócio e cálculo
│   ├── resource/
│   │   ├── SimulationResource.java   # Endpoints REST
│   │   └── SimulationRequest.java    # DTO de entrada com validações
│   └── exception/
│       └── ValidationExceptionMapper.java  # HTTP 400 em falhas de validação
└── test/java/com/caixaverso/
    ├── service/SimulationServiceTest.java   # 11 testes de serviço
    └── resource/SimulationResourceTest.java # 12 testes de integração HTTP
```

---

## Decisões técnicas

| Decisão | Motivo |
|---------|--------|
| `BigDecimal` + `MathContext(20, HALF_UP)` | Precisão financeira — sem `double` ou `float` |
| `quarkus-jacoco` | Coleta cobertura dentro do servidor de testes do Quarkus |
| `@JsonManagedReference` / `@JsonBackReference` | Evita loop de serialização JSON |
| `ValidationExceptionMapper` | Garante HTTP 400, nunca 500, em falhas de `@Valid` |
| `GenerationType.UUID` | IDs sem scripts externos |
| H2 in-memory + `drop-and-create` | Zero Docker, zero SQL manual |
| Calcular tudo em memória antes do `persist()` | Evita NULL em colunas NOT NULL no flush |
