# java-pr-case — Shopping Cart Service

A medium-sized Spring Boot application that exposes a small shopping-cart REST API backed
by a persistent database. It is intended as a code-review / pull-request exercise for
technical interviews.

## Tech stack

- Java 21
- Spring Boot 3.3 (Web, Data JPA, Validation)
- H2 database (file-based, so data survives restarts)
- Maven
- JUnit 5

## Domain model

- `Product` — a purchasable item with a name, description, price and stock.
- `Cart` — a collection of line items with a status (`ACTIVE` / `CHECKED_OUT`).
- `CartItem` — a product + quantity line within a cart.

Business rules live in the service layer:

- Adding the same product twice merges the quantities.
- Stock is validated when adding/updating items and again at checkout.
- Checkout decrements product stock and freezes the cart (no further edits).

## Running

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8080`. The H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/shopping-cart`).
Four demo products are seeded on first startup.

## REST API

### Products

| Method | Path                 | Description            |
|--------|----------------------|------------------------|
| GET    | `/api/products`      | List all products      |
| GET    | `/api/products/{id}` | Get a single product   |
| POST   | `/api/products`      | Create a product       |

### Carts

| Method | Path                                   | Description                     |
|--------|----------------------------------------|---------------------------------|
| POST   | `/api/carts`                           | Create an empty cart            |
| GET    | `/api/carts/{cartId}`                  | Get a cart with items and total |
| POST   | `/api/carts/{cartId}/items`            | Add an item                     |
| PUT    | `/api/carts/{cartId}/items/{itemId}`   | Update an item's quantity       |
| DELETE | `/api/carts/{cartId}/items/{itemId}`   | Remove an item                  |
| POST   | `/api/carts/{cartId}/checkout`         | Check the cart out              |

### Example

```bash
# create a cart
curl -X POST http://localhost:8080/api/carts

# add 2 units of product 1
curl -X POST http://localhost:8080/api/carts/1/items \
  -H 'Content-Type: application/json' \
  -d '{"productId": 1, "quantity": 2}'

# check out
curl -X POST http://localhost:8080/api/carts/1/checkout
```

## Tests

```bash
mvn test
```
