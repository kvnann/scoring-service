# Scoring Service

A Spring Boot REST API that decides whether a customer is eligible for a loan and up to which amount. The decision comes from a set of conditions (salary, number of active loans, account balance, default history) that are stored in PostgreSQL and can be switched on and off at runtime.

I built it during my internship at InTech. Prometheus and Grafana are part of the compose setup, and logs are written as JSON.

## Stack

- Java 21, Spring Boot 3.3 (Web, Data JPA, Actuator)
- PostgreSQL 15
- Micrometer, Prometheus, Grafana
- Logback with the logstash JSON encoder
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, Testcontainers
- Maven, Docker

## Running it

Copy the example environment file and set the two passwords:

```bash
cp .env.example .env
docker compose up --build
```

| Service    | URL                                       |
|------------|-------------------------------------------|
| API        | http://localhost:8080                     |
| Swagger UI | http://localhost:8080/swagger-ui.html     |
| Health     | http://localhost:8080/actuator/health     |
| Metrics    | http://localhost:8080/actuator/prometheus |
| Prometheus | http://localhost:9090                     |
| Grafana    | http://localhost:3000 (user `admin`, password from `.env`) |

To run the API outside Docker, start only the database with `docker compose up db` and then run:

```bash
export SPRING_DATASOURCE_PASSWORD=<the POSTGRES_PASSWORD from .env>
mvn spring-boot:run
```

By default it connects to `localhost:5438`, the port the `db` service publishes.

## API

Evaluate a customer with `POST /api/scoring/evaluate`:

```bash
curl -X POST http://localhost:8080/api/scoring/evaluate \
  -H "Content-Type: application/json" \
  -d '{
        "salary": 5000,
        "loanCount": 1,
        "accountBalance": 5000,
        "age": 30,
        "gender": "Male",
        "hasDefaultHistory": false
      }'
```

The response contains the decision, the eligible amount and the result of every condition that was evaluated.

Enable or disable a condition with `PUT /api/condition-configs/{type}/enable?enabled=true`. Conditions are loaded from the database on every request, so a change applies immediately.

## How scoring works

1. The enabled conditions are loaded from the `condition_configs` table.
2. They are evaluated in ascending priority order.
3. If a required condition fails, evaluation stops and the customer is rejected.
4. A failing optional condition does not reject the customer.
5. The customer is approved when no required condition failed and at least one condition passed. The eligible amount is the lowest amount among the passing conditions.
6. The result and every condition outcome are saved to the database.

The conditions that ship with the service are configured in `application.yml`:

| Type            | Required | Rule                                                  |
|-----------------|----------|-------------------------------------------------------|
| SalaryThreshold | yes      | Salary must reach a minimum, amount is salary times a multiplier |
| LoanCountLimit  | yes      | Rejects customers who already have too many loans     |
| AccountBalance  | no       | Amount is balance times a multiplier                  |
| DefaultHistory  | yes      | Rejects customers with a default (disabled by default) |

## Adding a condition

1. Implement the `Condition` interface in `com.intech.scoring.condition`. `HasDefaultHistoryCondition` is the smallest example.
2. Add a `case` for it in `ConditionFactory.createCondition`.
3. Add an entry under `scoring-service.conditions` in `application.yml`. It is written to the database on the first start. If the database already has data, insert the row into `condition_configs` yourself.

## Monitoring

Metrics on `/actuator/prometheus`:

- `scoring_requests_total`, `scoring_requests_successful_total`, `scoring_requests_failed_total`
- `scoring_condition_errors_total` per condition
- `scoring_condition_evaluation_seconds` per condition

A Grafana dashboard is provisioned from `grafana/provisioning/dashboards/api-monitoring.json`.

## Database

Hibernate creates the schema on startup (`ddl-auto: update`). `db/schema.sql` is a reference copy with three tables: `condition_configs`, `scoring_results` and `condition_evaluations`.

## Tests

```bash
mvn test
```

The condition classes and the scoring service have unit tests. The controller integration test starts a PostgreSQL container with Testcontainers, so Docker has to be running.
