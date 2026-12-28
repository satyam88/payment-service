# payment-service

Payment microservice: Spring Boot 4.2.1, Java 17, Maven. Generated with https://start.spring.io.

This is a training demo. It records payments but moves no real money. Never send it card or bank details.

## Run

```bash
./mvnw spring-boot:run
```

It listens on port 8081. Set `PORT` to change it. The data is kept in memory (H2) and is lost on restart.

## API

| Method | Path | Result |
|---|---|---|
| POST | `/api/payments` | Makes a payment (201), or 400 if the data is invalid |
| GET | `/api/payments` | All payments |
| GET | `/api/payments/{id}` | One payment, or 404 |
| POST | `/api/payments/{id}/refund` | Refunds a payment, or 409 if it is already refunded |
| GET | `/actuator/health` | Health, also `/liveness` and `/readiness` |
| GET | `/actuator/info` | The running version |

`method` is `CARD`, `UPI` or `NET_BANKING`.

```bash
curl -X POST localhost:8081/api/payments -H 'Content-Type: application/json' -d '{"orderId":1,"amount":499.50,"currency":"INR","method":"UPI"}'
```

The API has no sign-in. Add authentication before any real use.

## Test

```bash
./mvnw verify
```

## Docker

```bash
./mvnw verify && docker build -t payment-service . && docker run --rm -p 8081:8081 payment-service
```

## Azure DevOps pipeline

Push to `main` -> build and test -> image to Azure Container Registry -> AKS dev -> manual approval -> AKS prod.

| File | Purpose |
|---|---|
| `azure-pipelines.yml` | The pipeline, with the manual approval stage |
| `templates/deploy.yml` | Deploy stage reused for dev and prod. It rolls back if the new pod is not ready |
| `k8s/payment-service.yaml` | Kubernetes Deployment and Service |
| `infra/setup.sh` | One-time setup: registry and AKS cluster with namespaces `dev` and `prod` (billed) |

Before the first run, set `suffix` and `approver` in `azure-pipelines.yml`, and the same suffix in
`infra/setup.sh`.
