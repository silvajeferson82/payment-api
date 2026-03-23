# Payment API

API REST para recebimento e gerenciamento de pagamentos de debitos de pessoas fisicas e juridicas.

## Regra de negocio atendida

A API atende o fluxo proposto no desafio tecnico:

- recebe pagamentos e persiste com status inicial `PENDING_PROCESSING`;
- permite atualizacao de status por aplicacao terceira;
- permite listagem com filtros;
- permite exclusao logica (soft delete), marcando pagamento como inativo.

### Regras de transicao de status

- `PENDING_PROCESSING` -> `PROCESSED_SUCCESS` ou `PROCESSED_FAILURE`
- `PROCESSED_SUCCESS` -> nao pode ser alterado
- `PROCESSED_FAILURE` -> apenas `PENDING_PROCESSING`

### Regra de exclusao logica

- so pode excluir quando status estiver em `PENDING_PROCESSING`;
- exclusao logica define:
  - `deleted = true`
  - `status = INACTIVE`
  - `deleted_at` preenchido com data/hora da exclusao.

## Tecnologias

- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database
- Springdoc OpenAPI (Swagger UI)

## Como executar

```bash
./mvnw spring-boot:run
```

Aplicacao sobe por padrao em:

- API: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Imagem da documentacao:

![Swagger UI](./assets/image.png)

## Padrao de datas e auditoria

Os campos de auditoria retornados nas respostas usam `LocalDateTime`:

- `created_at`
- `updated_at`
- `deleted_at` (nulo enquanto nao excluido)

Exemplo:

```json
"created_at": "2026-03-23T03:10:45.123",
"updated_at": "2026-03-23T03:10:45.123",
"deleted_at": null
```

## Rotas da API

Base path versionado: `/v1/payments`

---

### 1) Criar pagamento

**POST** `/v1/payments`

#### Request (PIX)

```json
{
  "debtCode": 1001,
  "payerDocument": "12345678909",
  "paymentMethod": "PIX",
  "amount": 30.5
}
```

#### Request (BOLETO)

```json
{
  "debtCode": 1002,
  "payerDocument": "11444777000161",
  "paymentMethod": "BOLETO",
  "amount": 159.9
}
```

#### Request (CREDIT_CARD)

```json
{
  "debtCode": 1003,
  "payerDocument": "12345678909",
  "paymentMethod": "CREDIT_CARD",
  "cardNumber": "4111111111111111",
  "amount": 450.75
}
```

#### Request (DEBIT_CARD)

```json
{
  "debtCode": 1004,
  "payerDocument": "11444777000161",
  "paymentMethod": "DEBIT_CARD",
  "cardNumber": "5555555555554444",
  "amount": 89.99
}
```

#### Response de sucesso

Status: `201 Created`  
Header: `Location: http://localhost:8080/v1/payments/{id}`

```json
{
  "id": "be7b28f0-5037-4fd8-8dbf-8db1e43be0ae",
  "debtCode": 1001,
  "payerDocument": "12345678909",
  "paymentMethod": "PIX",
  "cardNumber": null,
  "amount": 30.50,
  "status": "PENDING_PROCESSING",
  "deleted": false,
  "created_at": "2026-03-23T03:10:45.123",
  "updated_at": "2026-03-23T03:10:45.123",
  "deleted_at": null
}
```

---

### 2) Atualizar status do pagamento

**PUT** `/v1/payments/{id}/status`

#### Request

```json
{
  "status": "PROCESSED_SUCCESS"
}
```

#### Response de sucesso

Status: `200 OK`

```json
{
  "id": "be7b28f0-5037-4fd8-8dbf-8db1e43be0ae",
  "debtCode": 1001,
  "payerDocument": "12345678909",
  "paymentMethod": "PIX",
  "cardNumber": null,
  "amount": 30.50,
  "status": "PROCESSED_SUCCESS",
  "deleted": false,
  "created_at": "2026-03-23T03:10:45.123",
  "updated_at": "2026-03-23T03:15:02.987",
  "deleted_at": null
}
```

---

### 3) Listar pagamentos (com filtros opcionais)

**GET** `/v1/payments`

Filtros opcionais:

- `debtCode` (Integer)
- `payerDocument` (String)
- `status` (`PENDING_PROCESSING`, `PROCESSED_SUCCESS`, `PROCESSED_FAILURE`, `INACTIVE`)

Exemplo:

`GET /v1/payments?debtCode=1001&payerDocument=12345678909&status=PENDING_PROCESSING`

#### Response de sucesso

Status: `200 OK`

```json
[
  {
    "id": "be7b28f0-5037-4fd8-8dbf-8db1e43be0ae",
    "debtCode": 1001,
    "payerDocument": "12345678909",
    "paymentMethod": "PIX",
    "cardNumber": null,
    "amount": 30.50,
    "status": "PENDING_PROCESSING",
    "deleted": false,
    "created_at": "2026-03-23T03:10:45.123",
    "updated_at": "2026-03-23T03:10:45.123",
    "deleted_at": null
  }
]
```

---

### 4) Excluir logicamente pagamento

**DELETE** `/v1/payments/{id}`

#### Response de sucesso

Status: `204 No Content`

Sem corpo de resposta.

## Casos de erro e respostas

Formato padrao de erro:

```json
{
  "timestamp": "2026-03-23T06:20:10.100Z",
  "status": 400,
  "error": "Bad Request",
  "message": "detalhe do erro",
  "path": "/v1/payments"
}
```

### 400 - Validacao de payload

Exemplo (CPF/CNPJ invalido):

#### Request

```json
{
  "debtCode": 1001,
  "payerDocument": "11111111111",
  "paymentMethod": "PIX",
  "amount": 30.5
}
```

#### Response

```json
{
  "timestamp": "2026-03-23T06:20:10.100Z",
  "status": 400,
  "error": "Bad Request",
  "message": "validPayerDocument: payerDocument must be a valid CPF or CNPJ",
  "path": "/v1/payments"
}
```

Exemplo (cartao obrigatorio para cartao de credito/debito):

```json
{
  "timestamp": "2026-03-23T06:21:33.010Z",
  "status": 400,
  "error": "Bad Request",
  "message": "cardNumberWhenRequired: cardNumber is required for credit or debit card payments",
  "path": "/v1/payments"
}
```

### 404 - Pagamento nao encontrado

Exemplo:

```json
{
  "timestamp": "2026-03-23T06:25:00.000Z",
  "status": 404,
  "error": "Not Found",
  "message": "Payment not found: 53b0b092-0f5c-4fb8-a64a-5ff2fa7f1e2d",
  "path": "/v1/payments/53b0b092-0f5c-4fb8-a64a-5ff2fa7f1e2d/status"
}
```

### 409 - Conflito de regra de negocio

Exemplo (transicao invalida de status):

```json
{
  "timestamp": "2026-03-23T06:27:18.777Z",
  "status": 409,
  "error": "Conflict",
  "message": "Invalid status transition from PROCESSED_SUCCESS to PROCESSED_FAILURE",
  "path": "/v1/payments/be7b28f0-5037-4fd8-8dbf-8db1e43be0ae/status"
}
```

Exemplo (exclusao nao permitida):

```json
{
  "timestamp": "2026-03-23T06:29:55.210Z",
  "status": 409,
  "error": "Conflict",
  "message": "Payment cannot be logically deleted when status is PROCESSED_SUCCESS",
  "path": "/v1/payments/be7b28f0-5037-4fd8-8dbf-8db1e43be0ae"
}
```

## Enumeracoes usadas

### PaymentMethod

- `BOLETO`
- `PIX`
- `CREDIT_CARD`
- `DEBIT_CARD`

### PaymentStatus

- `PENDING_PROCESSING`
- `PROCESSED_SUCCESS`
- `PROCESSED_FAILURE`
- `INACTIVE`
