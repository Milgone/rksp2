# ingest-service

Сервис для приема событий и их отправки в RabbitMQ. Экзаменационная работа 2.

## Установка и запуск

### Требования
- Java 17+
- Maven 3.6+
- RabbitMQ 3.x (запущен на localhost:5672)

### Клонирование/запуск
```bash
cd /Users/artemkondra/Desktop/rksp2/Kondrya
mvn clean install
mvn spring-boot:run
```

Сервис запустится на `http://localhost:8080`

## RabbitMQ

### Локальный запуск RabbitMQ (Docker)
```bash
docker run -d --hostname my-rabbit --name some-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

### Доступ к RabbitMQ Management UI
- URL: http://localhost:15672
- Username: `guest`
- Password: `guest`

### Параметры подключения в application.yaml
```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

## API Endpoints

### POST /api/v1/events
Отправляет событие в RabbitMQ очередь `events.raw`

**Request:**
```json
{
  "id": "event-123",
  "type": "purchase",
  "payload": {
    "userId": "user-456",
    "amount": 99.99
  }
}
```

**Response (202 Accepted):**
```json
"Event accepted and sent to queue"
```

**Response (400 Bad Request):**
```json
"Error processing event: ..."
```

## Swagger/OpenAPI

Документация доступна на: `http://localhost:8080/swagger-ui.html`

Или JSON спека: `http://localhost:8080/v3/api-docs`

## Структура проекта

```
src/main/java/ru/rksp/Kondrya/
├── config/
│   └── RabbitMQConfig.java        // Конфиг очереди, exchange, binding
├── controller/
│   └── EventController.java        // REST контроллер для /api/v1/events
├── service/
│   └── EventService.java          // Сервис отправки в RabbitMQ
├── model/
│   └── Event.java                 // POJO модель события
└── KondryaApplication.java        // Точка входа Spring Boot
```

## RabbitMQ Конфигурация

### Queue: `events.raw`
- Durable: true
- Auto-delete: false
- Exclusive: false

### Exchange: `events.exchange`
- Type: Direct
- Durable: true

### Binding
- Queue: `events.raw`
- Exchange: `events.exchange`
- Routing Key: `events.key`

## Тестирование

### Через curl
```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "id": "test-1",
    "type": "order",
    "payload": {"orderId": "12345"}
  }'
```

### Через RabbitMQ Management UI
1. Откройте http://localhost:15672
2. Логин: `guest` / пароль: `guest`
3. Перейдите на вкладку "Queues"
4. Выберите очередь `events.raw`
5. В разделе "Get messages" можно смотреть сообщения

## Maven dependencies

- `spring-boot-starter-webmvc` - для REST API
- `spring-boot-starter-amqp` - для RabbitMQ
- `springdoc-openapi-starter-webmvc-ui` - для Swagger
- `spring-boot-starter-test` - для тестов

## Полезные ссылки

- https://www.rabbitmq.com/ - официальный сайт RabbitMQ
- https://spring.io/projects/spring-amqp - Spring AMQP docs
- https://springdoc.org/ - OpenAPI 3.0 для Spring
- https://hub.docker.com/_/rabbitmq - Docker image RabbitMQ

## Порты

| Сервис | Порт | URL |
|--------|------|-----|
| Spring Boot | 8080 | http://localhost:8080 |
| RabbitMQ AMQP | 5672 | amqp://localhost:5672 |
| RabbitMQ Management | 15672 | http://localhost:15672 |

## Логины по умолчанию

### RabbitMQ
- Username: `guest`
- Password: `guest`

## Проблемы и решения

### java.lang.IllegalStateException: Unable to load property source from location 'classpath:/application.yaml'
Убедитесь что файл `application.yaml` находится в `src/main/resources/`

### org.springframework.amqp.AmqpConnectException: java.net.ConnectException: Connection refused
RabbitMQ не запущен. Запустите его через Docker или локально.

### 400 Bad Request при POST /api/v1/events
Проверьте JSON формат события. Должны быть поля: id, type, payload

## Версии

- Spring Boot: 4.0.3
- Java: 17
- Maven: 3.6+

## Автор

Кондря А.Д. (Экзаменационная работа 2)
