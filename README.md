# Delivery Microservices

Система управления доставкой на микросервисной архитектуре с использованием Spring Boot, Kafka и PostgreSQL.

## 🏗 Архитектура
Проект состоит из 4 модулей:

| Сервис | Порт | Описание |
|--------|------|----------|
| **order-service** | 8080 | Управление заказами, создание заказов, обработка оплат |
| **payment-service** | 8081 | Обработка платежей |
| **delivery-service** | 8082 | Управление доставкой, назначение курьеров |
| **common-libs** | - | Общие библиотеки, DTO, события Kafka |

## 🔄 Flow взаимодействия
### 1. Клиент создает заказ → order-service

### 2. order-service → payment-service (HTTP)

### 3. payment-service обрабатывает платеж

### 4. order-service → Kafka (OrderPaidEvent)

### 5. delivery-service слушает Kafka → создает доставку

### 6. delivery-service → Kafka (DeliveryAssignedEvent)

### 7. order-service слушает Kafka → обновляет статус заказа

## 🛠 Технологии
- **Java 21**
- **Spring Boot 4.0.6**
- **Spring Data JPA**
- **Spring Kafka**
- **PostgreSQL 17**
- **Apache Kafka** (KRaft mode)
- **Docker & Docker Compose**
- **MapStruct**
- **Lombok**
- **SpringDoc OpenAPI (Swagger)**
- **Gradle (Kotlin DSL)**

## 📋 Требования
- JDK 21
- Docker и Docker Compose
- Gradle 9.x

## 📦 Структура проекта

### Основные модули

- **common-libs** — Общие библиотеки, DTO и события Kafka
  - `http/kafka/` — Kafka события (OrderPaidEvent, DeliveryAssignedEvent)
  - `http/order/` — DTO для заказов
  - `http/payment/` — DTO для платежей

- **order-service** (порт 8080) — Сервис управления заказами
  - `api/` — REST контроллеры
  - `domain/` — Бизнес-логика
  - `domain/db/` — JPA сущности и репозитории
  - `external/` — HTTP клиенты (payment-service)
  - `kafka/` — Kafka producers и consumers

- **payment-service** (порт 8081) — Сервис обработки платежей
  - `api/` — REST контроллеры
  - `domain/` — Бизнес-логика
  - `domain/db/` — JPA сущности и репозитории

- **delivery-service** (порт 8082) — Сервис управления доставкой
  - `domain/` — Бизнес-логика
  - `domain/db/` — JPA сущности и репозитории
  - `kafka/` — Kafka consumers и producers

### Конфигурация

- `docker-compose.yml` — Инфраструктура (PostgreSQL, Kafka)
- `.env.example` — Пример переменных окружения
- `build.gradle.kts` — Корневой Gradle build файл
- `settings.gradle.kts` — Настройки модулей