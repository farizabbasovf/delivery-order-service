# 📦 Delivery Order Service

Order Service — delivery sisteminin əsas komponenti. Sifarişlərin yaradılması, statusunun idarə edilməsi, kuryer təyin edilməsi (sinxron Feign ilə) və hadisələrin RabbitMQ vasitəsilə yayımlanmasından məsuldur.

---

## 📋 Tələblər (Specification)

- Sifariş yarat (`POST /api/orders`)
  - Pickup və delivery ünvanlarını saxla
  - Qiyməti hesabla
  - Mövcud kuryer tap (Courier Service-ə Feign ilə sinxron sorğu)
  - Kuryer varsa → status = `ASSIGNED` + courierId təyin edilir
  - Kuryer yoxdursa → sifariş `REJECTED` olur, heç bir event yayımlanmır
- Sifariş statusunu yenilə
  - `PATCH /api/orders/{id}/pickup` → `PICKED_UP`
  - `PATCH /api/orders/{id}/deliver` → `DELIVERED` (yalnız `PICKED_UP` statusundan)
- Sifariş məlumatlarını gör (`GET /api/orders/{id}`)
- Hadisələr (Events):
  - `ORDER_CREATED`
  - `ORDER_ASSIGNED`
  - `ORDER_DELIVERED`

---

## 🚀 İmplementasiya (Current State)

### ✅ Entity & Database
- `OrderEntity` (JPA + Lombok)
- Liquibase changelog ilə `orders` cədvəli
- PostgreSQL əlaqəsi

### ✅ DTO
- `CreateOrderRequest` — `pickupAddress`, `deliveryAddress`, `customerId`
- `OrderResponse` — `id`, `status`, `price`, `courierId`, `createdAt`, `updatedAt`
- `CourierResponse` — Feign cavabı üçün

### ✅ Repository & Service
- CRUD əməliyyatları
- `createOrder` — kuryer axtarışı, qiymət hesablanması, order yaradılması
- `markAsPickedUp` — status keçid validasiyası
- `markAsDelivered` — status keçid validasiyası + `ORDER_DELIVERED` event
- `getOrder` — order tapılmadıqda `OrderNotFoundException`

### ✅ Event Publishing (RabbitMQ)
- `ORDER_CREATED` → Payment Service + Notification Service
- `ORDER_ASSIGNED` → Courier Service + Notification Service
- `ORDER_DELIVERED` → Payment Service + Courier Service + Notification Service

### ✅ Feign Client
- `CourierClient` → Courier Service-dən azad kuryer alır (`GET /api/couriers/available`)

### ✅ Exception Handling
- `OrderNotFoundException` → 404
- `InvalidOrderStateException` → 409
- `NoCourierAvailableException` → 503
- `GlobalExceptionHandler` (`@RestControllerAdvice`)

### ✅ Controller
- `POST /api/orders` — sifariş yarat
- `GET /api/orders/{id}` — sifariş məlumatları
- `GET /api/orders/customer/{customerId}` — müştərinin sifarişləri
- `GET /api/orders/courier/{courierId}` — kuryerin sifarişləri
- `PATCH /api/orders/{id}/pickup` — statusu `PICKED_UP` et
- `PATCH /api/orders/{id}/deliver` — statusu `DELIVERED` et

---

## ⚠️ Növbəti addımlar (Next Steps)

- `calculatePrice` — real məntiq (məsafə, tarif)
- Unit və integration testlər
- Courier Service, Payment Service, Notification Service-in tamamlanması

---

## 🌐 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders` | Sifariş yarat |
| `GET` | `/api/orders/{id}` | Sifarişi ID ilə gör |
| `GET` | `/api/orders/customer/{customerId}` | Müştərinin sifarişləri |
| `GET` | `/api/orders/courier/{courierId}` | Kuryerin sifarişləri |
| `PATCH` | `/api/orders/{id}/pickup` | Statusu PICKED_UP et |
| `PATCH` | `/api/orders/{id}/deliver` | Statusu DELIVERED et |

---

---

## ⚙️ Konfiqurasiya

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/order_db
  rabbitmq:
    host: localhost
    port: 5672
```

---

## 🛠️ Texnologiyalar

| Texnologiya | Məqsəd |
|---|---|
| Java 17 | Proqramlaşdırma dili |
| Spring Boot 3.2 | Framework |
| Spring Data JPA | Verilənlər bazası |
| Spring AMQP | RabbitMQ inteqrasiyası |
| OpenFeign | Sinxron servis kommunikasiyası |
| PostgreSQL | Verilənlər bazası |
| Liquibase | DB migration |
| Lombok | Boilerplate azaltma |
| Docker | İnfrastruktur |

---

## 🚀 Başlamaq

### Tələblər
- Java 17+
- Docker Desktop

### İnfrastrukturu qaldır
```bash
docker-compose up -d
```

### Servisi işlət
```bash
./gradlew bootRun
```
