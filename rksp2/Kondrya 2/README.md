# processor-service

Микросервис для обработки событий из RabbitMQ, сохранения в PostgreSQL и агрегации в ClickHouse. Экзаменационная работа 2.

## Требования

- Java 17+
- Maven 3.6+
- Docker и Docker Compose
- RabbitMQ 3.x
- PostgreSQL 15
- ClickHouse (latest)

## Структура проекта

```
src/main/java/ru/rksp/Kondrya/
├── config/
│   ├── RabbitMQConfig.java      // Конфигурация RabbitMQ - очередь, exchange, binding
│   └── ClickHouseConfig.java    // Конфигурация подключения к ClickHouse
├── controller/
│   └── EventController.java     // REST контроллер POST /api/v1/events/count
├── listener/
│   └── EventListener.java       // Слушатель очереди events.raw
├── service/
│   ├── EventService.java        // Сервис подсчета и записи событий
│   └── ClickHouseService.java   // Сервис для работы с ClickHouse
├── model/
│   └── RawCarEvent.java         // JPA Entity для таблицы raw_car_events
├── repository/
│   └── RawCarEventRepository.java // Spring Data JPA репозиторий
├── dto/
│   └── EventCountResponse.java  // DTO для ответа API
├── util/
│   └── ClickHouseDataSource.java // Утилита для подключения к ClickHouse
└── KondryaApplication.java      // Точка входа Spring Boot с @EnableRabbit
```

## Быстрый старт

### 1. Запуск контейнеров (PostgreSQL, ClickHouse, RabbitMQ)

```bash
cd /Users/artemkondra/Desktop/rksp2/Kondrya\ 2
docker-compose up -d
```

Проверка статуса:
```bash
docker-compose ps
```

### 2. Сборка проекта

```bash
mvn clean install
```

### 3. Запуск приложения

```bash
mvn spring-boot:run
```

Сервис запустится на `http://localhost:8081`

## Порты и доступ

| Сервис | Порт | Хост |
|--------|------|------|
| processor-service | 8081 | http://localhost:8081 |
| RabbitMQ AMQP | 5672 | amqp://localhost:5672 |
| RabbitMQ Management | 15672 | http://localhost:15672 |
| PostgreSQL | 5433 | postgresql://localhost:5433 |
| ClickHouse HTTP | 8123 | http://localhost:8123 |
| ClickHouse Native | 9000 | tcp://localhost:9000 |

## API Endpoints

### POST /api/v1/events/count

Получает количество событий из PostgreSQL и записывает статистику в ClickHouse.

**Request:**
```bash
curl -X POST http://localhost:8081/api/v1/events/count
```

**Response (200 OK):**
```json
{
  "eventCount": 42,
  "message": "Events counted and recorded"
}
```

**Response (500 Internal Server Error):**
```json
{
  "eventCount": 0,
  "message": "Error: ..."
}
```

## Swagger документация

Доступна на: `http://localhost:8081/swagger-ui.html`

JSON спека: `http://localhost:8081/v3/api-docs`

## Конфигурация базы данных

### PostgreSQL

**Подключение:**
- Host: localhost:5433
- Database: events_db
- Username: postgres
- Password: postgres

**Таблица raw_car_events:**
```
id              SERIAL PRIMARY KEY
identifier      VARCHAR(255)
car_number      VARCHAR(20)
brand           VARCHAR(100)
model           VARCHAR(100)
year_of_release INT
event_date      TIMESTAMP
created_at      TIMESTAMP
```

**Индексы:**
- idx_event_date (event_date)
- idx_car_number (car_number)

### ClickHouse

**Подключение:**
- Host: localhost:8123
- Database: events_db
- Username: default
- Password: (пусто)

**Таблица car_events_aggregates:**
```
record_date_time DateTime
event_count      UInt64
```

**Engine:** MergeTree()

## RabbitMQ конфигурация

### Очередь: events.raw
- Durable: true
- Auto-delete: false

### Exchange: events.exchange
- Type: Direct
- Durable: true

### Binding
- Queue: events.raw
- Exchange: events.exchange
- Routing Key: events.key

## Логины по умолчанию

### RabbitMQ Management
- Username: `guest`
- Password: `guest`
- URL: http://localhost:15672

### PostgreSQL
- Username: `postgres`
- Password: `postgres`

### ClickHouse
- Username: `default`
- Password: (пусто)

## Проверка работоспособности

### 1. Проверить RabbitMQ

```bash
curl -u guest:guest http://localhost:15672/api/healthchecks/node
```

### 2. Проверить PostgreSQL

```bash
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT COUNT(*) FROM raw_car_events;"
```

### 3. Проверить ClickHouse

```bash
curl 'http://localhost:8123/?query=SELECT%20COUNT(*)%20FROM%20events_db.car_events_aggregates'
```

### 4. Получить статистику событий

```bash
curl -X POST http://localhost:8081/api/v1/events/count
```

## Сценарии работы

### Сценарий 1: Прием и сохранение событий
1. Сервис ingest-service получает POST /api/v1/events
2. Отправляет событие в RabbitMQ очередь events.raw
3. **processor-service** слушает очередь и сохраняет события в PostgreSQL

### Сценарий 2: Подсчет и запись статистики
1. Клиент делает POST /api/v1/events/count к processor-service
2. Сервис подсчитывает события в PostgreSQL
3. Записывает статистику в ClickHouse с временной меткой

## Maven зависимости

- `spring-boot-starter-webmvc` - REST API
- `spring-boot-starter-amqp` - RabbitMQ интеграция
- `spring-boot-starter-data-jpa` - ORM для PostgreSQL
- `postgresql` - PostgreSQL драйвер
- `clickhouse-jdbc` - ClickHouse JDBC драйвер
- `springdoc-openapi-starter-webmvc-ui` - Swagger OpenAPI 3.0

## Тестирование

### Полный тестовый сценарий

1. Запустить контейнеры:
```bash
docker-compose up -d
```

2. Запустить processor-service:
```bash
mvn spring-boot:run
```

3. Запустить ingest-service (в отдельном терминале) из папки Kondrya:
```bash
cd ../Kondrya
mvn spring-boot:run
```

4. Отправить событие через ingest-service:
```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "id": "event-123",
    "type": "car_event",
    "payload": {
      "identifier": "car-001",
      "carNumber": "А001АА77",
      "brand": "Toyota",
      "model": "Camry",
      "yearOfRelease": 2020,
      "eventDate": "2026-02-24T12:00:00"
    }
  }'
```

5. Получить статистику:
```bash
curl -X POST http://localhost:8081/api/v1/events/count
```

6. Проверить данные в ClickHouse:
```bash
curl 'http://localhost:8123/?query=SELECT%20*%20FROM%20events_db.car_events_aggregates'
```

## Остановка контейнеров

```bash
docker-compose down
```

Для удаления данных:
```bash
docker-compose down -v
```

## SQL скрипты

**PostgreSQL инициализация:** `sql/postgres-init.sql`
**ClickHouse инициализация:** `sql/clickhouse-init.sql`

## Версии

- Spring Boot: 4.0.3
- Java: 17
- Maven: 3.6+
- PostgreSQL: 15
- ClickHouse: latest
- RabbitMQ: 3-management

## Решение проблем

### org.postgresql.util.PSQLException: Connection refused
PostgreSQL контейнер не запущен. Выполните `docker-compose up -d`

### com.clickhouse.client.exceptions.ClickHouseException: Refused to connect
ClickHouse контейнер не запущен. Проверьте `docker-compose ps`

### org.springframework.amqp.AmqpConnectException: Connection refused
RabbitMQ не запущен. Проверьте статус контейнера.

### Таблицы не созданы в БД
Проверьте логи контейнеров:
```bash
docker-compose logs postgres
docker-compose logs clickhouse
```

## Автор

Кондря А.Д. (Экзаменационная работа 2)
