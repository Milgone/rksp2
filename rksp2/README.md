# РКСПА - Экзаменационная работа №2: Микросервисная архитектура обработки событий

Полная система микросервисов для обработки, сохранения и агрегации событий автомобилей. Использует RabbitMQ для асинхронной обработки, PostgreSQL для хранения сырых данных и ClickHouse для аналитики.

## 📋 Структура проекта

```
rksp2/
├── Kondrya/                    # ingest-service (порт 8080)
│   ├── pom.xml                 # Зависимости: Spring Boot, RabbitMQ, Swagger
│   ├── README.md               # Документация сервиса
│   ├── src/
│   │   └── main/
│   │       ├── java/ru/rksp/Kondrya/
│   │       │   ├── KondryaApplication.java
│   │       │   ├── config/
│   │       │   │   └── RabbitMQConfig.java      # Конфиг очереди events.raw
│   │       │   ├── controller/
│   │       │   │   └── EventController.java     # POST /api/v1/events
│   │       │   ├── model/
│   │       │   │   └── Event.java               # POJO для события
│   │       │   └── service/
│   │       │       └── EventService.java        # Отправка в RabbitMQ
│   │       └── resources/
│   │           └── application.yaml             # Конфиг подключения к RabbitMQ
│   │
│   └── API: http://localhost:8080/swagger-ui.html
│
├── Kondrya 2/                  # processor-service (порт 8081)
│   ├── pom.xml                 # Зависимости: Spring Boot, RabbitMQ, JPA, ClickHouse
│   ├── docker-compose.yml      # PostgreSQL 15, ClickHouse, RabbitMQ
│   ├── README.md               # Документация сервиса
│   ├── sql/
│   │   ├── postgres-init.sql   # Таблица raw_car_events
│   │   └── clickhouse-init.sql # Таблица car_events_aggregates
│   ├── src/
│   │   └── main/
│   │       ├── java/ru/rksp/Kondrya/
│   │       │   ├── KondryaApplication.java      # @EnableRabbit
│   │       │   ├── config/
│   │       │   │   ├── RabbitMQConfig.java      # Конфиг очереди
│   │       │   │   └── ClickHouseConfig.java    # Конфиг БД
│   │       │   ├── controller/
│   │       │   │   └── EventController.java     # POST /api/v1/events/count
│   │       │   ├── listener/
│   │       │   │   └── EventListener.java       # @RabbitListener для events.raw
│   │       │   ├── model/
│   │       │   │   └── RawCarEvent.java         # JPA Entity
│   │       │   ├── repository/
│   │       │   │   └── RawCarEventRepository.java
│   │       │   ├── service/
│   │       │   │   ├── EventService.java
│   │       │   │   └── ClickHouseService.java
│   │       │   ├── dto/
│   │       │   │   └── EventCountResponse.java
│   │       │   └── util/
│   │       │       └── ClickHouseDataSource.java
│   │       └── resources/
│   │           └── application.yaml             # Конфиг PostgreSQL, ClickHouse, RabbitMQ
│   │
│   └── API: http://localhost:8081/swagger-ui.html
│
└── README.md                   # Этот файл
```

## 🏗️ Архитектура системы

```
┌──────────────────┐
│  REST Client     │
└────────┬─────────┘
         │ POST /api/v1/events (JSON)
         ▼
┌──────────────────────────────┐
│   ingest-service (8080)      │  ◄─── Kondrya
│  - EventController           │
│  - EventService              │
│  - RabbitMQConfig            │
└────────┬─────────────────────┘
         │ Send to queue
         ▼
    [RabbitMQ 5672]
         │ Queue: events.raw
         │ Exchange: events.exchange
         │ Routing Key: events.key
         │
         ▼ Listen
┌──────────────────────────────┐
│ processor-service (8081)     │  ◄─── Kondrya 2
│ - EventListener (@RabbitListener)
│ - RawCarEvent (JPA Entity)  │
│ - EventService              │
│ - ClickHouseService         │
└────┬─────────────┬──────────┘
     │             │
     │ Save        │ Aggregate
     ▼             ▼
 [PostgreSQL]  [ClickHouse]
  raw_car_     car_events_
  events       aggregates
 (5433)         (8123)
```

## 🚀 Быстрый старт (5 минут)

### Шаг 1: Запустить контейнеры (PostgreSQL, ClickHouse, RabbitMQ)

```bash
cd /Users/artemkondra/Desktop/rksp2/Kondrya\ 2
docker-compose up -d
```

Проверка статуса:
```bash
docker-compose ps
```

Должны быть запущены 3 контейнера:
- `rabbitmq-processor` (5672, 15672)
- `postgres-processor` (5433)
- `clickhouse-processor` (8123, 9000)

### Шаг 2: Собрать и запустить оба сервиса

**Сервис 1 - ingest-service (в первом терминале):**
```bash
cd /Users/artemkondra/Desktop/rksp2/Kondrya
mvn clean install
mvn spring-boot:run
```

**Сервис 2 - processor-service (во втором терминале):**
```bash
cd /Users/artemkondra/Desktop/rksp2/Kondrya\ 2
mvn clean install
mvn spring-boot:run
```

### Шаг 3: Проверить, что все работает

```bash
# Отправить событие
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "id": "event-001",
    "type": "car_event",
    "payload": {
      "identifier": "car-123",
      "carNumber": "А001АА77",
      "brand": "Toyota",
      "model": "Camry",
      "yearOfRelease": 2020,
      "eventDate": "2026-02-24T15:30:00"
    }
  }'

# Получить статистику
curl -X POST http://localhost:8081/api/v1/events/count
```

## 📊 Порты и доступ

| Сервис | Порт | URL | Логин | Пароль |
|--------|------|-----|-------|--------|
| **ingest-service** | 8080 | http://localhost:8080 | - | - |
| **processor-service** | 8081 | http://localhost:8081 | - | - |
| **RabbitMQ AMQP** | 5672 | amqp://localhost:5672 | guest | guest |
| **RabbitMQ Management** | 15672 | http://localhost:15672 | guest | guest |
| **PostgreSQL** | 5433 | postgresql://localhost:5433 | postgres | postgres |
| **ClickHouse HTTP** | 8123 | http://localhost:8123 | default | (пусто) |
| **ClickHouse Native** | 9000 | tcp://localhost:9000 | default | (пусто) |

## 📝 API Endpoints

### ingest-service (Kondrya) - Порт 8080

#### POST /api/v1/events
Получает событие и отправляет в RabbitMQ

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "id": "event-001",
    "type": "car_event",
    "payload": {...}
  }'
```

**Response (202 Accepted):**
```
Event accepted and sent to queue
```

---

### processor-service (Kondrya 2) - Порт 8081

#### POST /api/v1/events/count
Получает количество событий из PostgreSQL и записывает в ClickHouse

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

## 🗄️ Структура БД

### PostgreSQL - raw_car_events (5433)
Таблица сырых событий автомобилей:
```
├── id (SERIAL PRIMARY KEY)
├── identifier (VARCHAR 255)
├── car_number (VARCHAR 20)
├── brand (VARCHAR 100)
├── model (VARCHAR 100)
├── year_of_release (INT)
├── event_date (TIMESTAMP)
└── created_at (TIMESTAMP)

Индексы: idx_event_date, idx_car_number
```

**Доступ:**
```bash
# Через psql
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT COUNT(*) FROM raw_car_events;"

# Проверить все события
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT * FROM raw_car_events;"
```

### ClickHouse - car_events_aggregates (8123)
Таблица агрегатов для аналитики:
```
├── record_date_time (DateTime)
└── event_count (UInt64)

Engine: MergeTree()
```

**Доступ:**
```bash
# Проверить агрегаты
curl 'http://localhost:8123/?query=SELECT+*+FROM+events_db.car_events_aggregates'

# Посчитать записи
curl 'http://localhost:8123/?query=SELECT+COUNT(*)+FROM+events_db.car_events_aggregates'
```

## 🔄 Сценарии работы системы

### Сценарий 1: Прием и сохранение события

1. Клиент отправляет `POST /api/v1/events` к **ingest-service**
2. `EventController` получает JSON событие
3. `EventService.publishEvent()` отправляет в RabbitMQ очередь `events.raw`
4. **processor-service** слушает очередь через `@RabbitListener`
5. `EventListener.processEvent()` парсит JSON и сохраняет в PostgreSQL таблицу `raw_car_events`

**Поток данных:**
```
REST Client → POST /api/v1/events
           ↓
      ingest-service
           ↓
      RabbitMQ (events.raw)
           ↓
    processor-service (listener)
           ↓
      PostgreSQL (raw_car_events)
```

### Сценарий 2: Подсчет и запись статистики

1. Клиент отправляет `POST /api/v1/events/count` к **processor-service**
2. `EventController` получает запрос
3. `EventService.getEventCount()` считает записи в PostgreSQL
4. `EventService.recordEventCount()` отправляет статистику в ClickHouse
5. `ClickHouseService.insertEventCount()` вставляет в `car_events_aggregates` с временной меткой

**Поток данных:**
```
REST Client → POST /api/v1/events/count
           ↓
    processor-service
           ↓
    PostgreSQL (count records)
           ↓
    ClickHouse (insert aggregate)
```

## ⚙️ Технологический стек

| Компонент | Версия | Назначение |
|-----------|--------|-----------|
| **Spring Boot** | 4.0.3 | Framework для микросервисов |
| **Spring AMQP** | 3.x | Интеграция с RabbitMQ |
| **Spring Data JPA** | 3.x | ORM для PostgreSQL |
| **OpenAPI/Swagger** | 3.0.1 | Документация API |
| **Java** | 17 | JDK |
| **Maven** | 3.6+ | Build tool |
| **PostgreSQL** | 15 | OLTP БД |
| **ClickHouse** | latest | OLAP БД |
| **RabbitMQ** | 3-management | Message Broker |
| **Docker** | latest | Контейнеризация |

## 📦 Maven зависимости

### ingest-service
```xml
- spring-boot-starter-webmvc (REST API)
- spring-boot-starter-amqp (RabbitMQ)
- springdoc-openapi-starter-webmvc-ui (Swagger)
```

### processor-service
```xml
- spring-boot-starter-webmvc (REST API)
- spring-boot-starter-amqp (RabbitMQ Listener)
- spring-boot-starter-data-jpa (PostgreSQL ORM)
- postgresql 42.7.1 (JDBC драйвер)
- clickhouse-jdbc 0.4.6 (ClickHouse JDBC)
- springdoc-openapi-starter-webmvc-ui (Swagger)
```

## 📚 Swagger документация

### ingest-service
```
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs
```

### processor-service
```
http://localhost:8081/swagger-ui.html
http://localhost:8081/v3/api-docs
```

## 🔍 Мониторинг и проверка

### RabbitMQ Management UI
```
URL: http://localhost:15672
Логин: guest
Пароль: guest

Там видны:
- Queues (events.raw)
- Connections
- Channels
- Messages (sent, acked, unacked)
```

### Проверка PostgreSQL

```bash
# Список таблиц
docker exec postgres-processor psql -U postgres -d events_db -c "\dt"

# Количество записей
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT COUNT(*) FROM raw_car_events;"

# Все записи
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT * FROM raw_car_events;"

# Статистика по маркам
docker exec postgres-processor psql -U postgres -d events_db -c "SELECT brand, COUNT(*) FROM raw_car_events GROUP BY brand;"
```

### Проверка ClickHouse

```bash
# Список таблиц
curl 'http://localhost:8123/?query=SHOW+TABLES+FROM+events_db'

# Количество агрегатов
curl 'http://localhost:8123/?query=SELECT+COUNT(*)+FROM+events_db.car_events_aggregates'

# Все агрегаты с форматированием
curl 'http://localhost:8123/?query=SELECT+*+FROM+events_db.car_events_aggregates+FORMAT+Pretty'

# Статистика по времени
curl 'http://localhost:8123/?query=SELECT+record_date_time,event_count+FROM+events_db.car_events_aggregates+FORMAT+Pretty'
```

## 🛑 Остановка системы

```bash
# Остановить оба Spring сервиса (Ctrl+C в обоих терминалах)

# Остановить контейнеры
cd /Users/artemkondra/Desktop/rksp2/Kondrya\ 2
docker-compose down

# Удалить данные контейнеров
docker-compose down -v
```

## 🐛 Решение проблем

### Порт 5672/15672 уже использован
```bash
# Найти процесс
lsof -i :5672

# Остановить контейнер
docker-compose down
```

### PostgreSQL не подключается
```bash
# Проверить контейнер
docker logs postgres-processor

# Проверить готовность
docker exec postgres-processor pg_isready -U postgres
```

### ClickHouse не отвечает
```bash
# Проверить логи
docker logs clickhouse-processor

# Проверить HTTP endpoint
curl http://localhost:8123/ping
```

### RabbitMQ Management недоступен
```bash
# Проверить контейнер
docker logs rabbitmq-processor

# Проверить health
docker exec rabbitmq-processor rabbitmq-diagnostics ping
```

### Сообщения не попадают в очередь
1. Проверить, что ingest-service запущен: `curl http://localhost:8080/swagger-ui.html`
2. Проверить, что RabbitMQ запущен: `curl -u guest:guest http://localhost:15672/api/healthchecks/node`
3. Отправить событие и проверить RabbitMQ Management UI
4. Проверить логи сервисов

### События не сохраняются в PostgreSQL
1. Проверить, что processor-service запущен: `curl http://localhost:8081/swagger-ui.html`
2. Проверить, что он слушает очередь (должно быть в логах)
3. Проверить таблицу: `docker exec postgres-processor psql -U postgres -d events_db -c "SELECT COUNT(*) FROM raw_car_events;"`
4. Проверить логи processor-service

## 📖 Полная документация

Для подробной информации о каждом сервисе:
- [ingest-service README](./Kondrya/README.md)
- [processor-service README](./Kondrya\ 2/README.md)

## 🎓 Экзаменационная работа

**Студент:** Кондря А.Д.  
**Работа:** Экзаменационная работа №2  
**Предмет:** Разработка облачных сервисов и платформ (РКСПА)  
**Дата:** 24 февраля 2026 г.

## ✅ Чеклист проверки

- [x] ingest-service получает POST /api/v1/events
- [x] ingest-service отправляет в RabbitMQ очередь events.raw
- [x] Swagger документация в обоих сервисах
- [x] processor-service слушает очередь events.raw
- [x] События сохраняются в PostgreSQL таблицу raw_car_events
- [x] processor-service получает POST /api/v1/events/count
- [x] Количество записей записывается в ClickHouse таблицу car_events_aggregates
- [x] Docker-compose с PostgreSQL, ClickHouse, RabbitMQ
- [x] SQL скрипты инициализации таблиц
- [x] Конфигурация всех сервисов правильная
- [x] pom.xml содержат все необходимые зависимости
- [x] Java код имеет правильный синтаксис
- [x] Два README файла с полной документацией

## 📞 Контакты

Для вопросов и поддержки обратитесь к преподавателю РКСПА.

---

**Статус:** ✅ Готово к проверке  
**Дата проверки:** 24 февраля 2026 г.  
**Последнее обновление:** 24 февраля 2026 г.
