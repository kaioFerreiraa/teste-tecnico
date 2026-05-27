# Coupon API

API REST para gerenciamento de cupons de desconto, desenvolvida com Spring Boot.

---

## Tecnologias

- Java 17
- Spring Boot 3
- Spring Data JPA
- H2 (banco em memória)
- Swagger / OpenAPI
- Docker & Docker Compose
- JUnit 5 + Mockito

---

## Como rodar

### Com Docker (recomendado)

Pré-requisitos: Docker e Docker Compose instalados.

```bash
docker-compose up --build
```

A aplicação estará disponível em `http://localhost:8080`.

---

### Sem Docker (Maven)

Pré-requisitos: Java 17 e Maven instalados.

```bash
./mvnw spring-boot:run
```

---

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/v1/coupons` | Cria um novo cupom |
| `GET` | `/api/v1/coupons/{id}` | Busca um cupom pelo ID |
| `DELETE` | `/api/v1/coupons/{id}` | Realiza soft delete de um cupom |

### Exemplo de criação (POST `/api/v1/coupons`)

**Request:**
```json
{
  "code": "AB#123",
  "description": "Cupom de desconto verão",
  "discountValue": 15.00,
  "expirationDate": "2026-12-31T23:59:59",
  "published": true
}
```

**Response `201 Created`:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "code": "AB123",
  "description": "Cupom de desconto verão",
  "discountValue": 15.00,
  "expirationDate": "2026-12-31T23:59:59",
  "status": "ACTIVE",
  "published": true,
  "redeemed": false
}
```

> O campo `code` é sanitizado automaticamente: caracteres especiais são removidos antes de salvar, garantindo exatamente 6 caracteres alfanuméricos.

---

## Documentação interativa (Swagger)

Acesse após subir a aplicação:

```
http://localhost:8080/swagger-ui/index.html
```

---

## Console do banco H2

Disponível para inspeção local em:

```
http://localhost:8080/h2-console
```

- **JDBC URL:** `jdbc:h2:mem:coupondb`
- **Usuário:** `sa`
- **Senha:** *(vazio)*

---

## Rodar os testes

```bash
./mvnw test
```

---

## Regras de negócio

- O código do cupom é alfanumérico com exatamente **6 caracteres** após sanitização (caracteres especiais são removidos automaticamente).
- O valor de desconto deve ser **maior ou igual a 0,5**.
- A data de expiração **não pode estar no passado**.
- O campo `published` é opcional (padrão: `false`).
- A exclusão é sempre um **soft delete** — o registro permanece no banco com `deleted = true` e não aparece nas consultas.
- Não é possível deletar um cupom que já foi deletado.
