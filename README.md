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
delivery/
├── common-libs/              # Общие библиотеки и DTO
│   └── src/main/java/com/example/common/
│       ├── http/
│       │   ├── kafka/        # Kafka события
│       │   ├── order/        # DTO для заказов
│       │   └── payment/      # DTO для платежей
├── order-service/            # Сервис заказов
│   ├── api/                  # REST контроллеры
│   ├── domain/               # Бизнес-логика
│   │   └── db/               # JPA сущности и репозитории
│   ├── external/             # HTTP клиенты
│   └── kafka/                # Kafka producers/consumers
├── payment-service/          # Сервис платежей
├── delivery-service/         # Сервис доставки
├── docker-compose.yml        # Инфраструктура
└── build.gradle.kts          # Корневой build файл