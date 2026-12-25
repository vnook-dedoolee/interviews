# Умные Часы — Smart Watch

## Задание

Написать приложение **«Умные Часы»** на Spring Boot.

Реализовать 2 REST-эндпоинта:
- **Выбрать режим** — устанавливает режим работы для часов
- **Показать** — возвращает результат в зависимости от текущего режима

Поддержать 2 режима работы:
- **TIME** — показать текущее время
- **WEATHER** — показать погоду

---

## Стек

- **Spring Boot 3.2.3**
- **Java 17**
- **Spring Data JPA** — хранение режимов с нативными запросами (upsert)
- **Spring Kafka** — отправка событий об изменении режима
- **H2 Database** — встроенная БД в памяти
- **Lombok** — уменьшение boilerplate
- **Maven**

---

## Структура

```
src/main/java/ru/vnook_dedoolee/
├── SmartWatchApplication.java          — точка входа
├── controller/
│   └── WatchController.java            — REST контроллер
├── entity/
│   └── WatchModeEntity.java            — JPA сущность режима
├── enums/
│   └── WatchModeEnum.java              — перечисление режимов (TIME, WEATHER)
├── repository/
│   └── WatchModeRepository.java        — JPA репозиторий (нативный upsert)
├── service/
│   └── WatchService.java               — бизнес-логика
├── producer/
│   └── WatchModeKafkaProducer.java     — отправка событий в Kafka
└── dto/
    └── WatchModeEvent.java             — DTO для Kafka-событий
```

---

## База данных

Режимы устройств хранятся в H2 в памяти. Таблица `watch_mode_entity`:

| Колонка         | Тип    | Описание                       |
|-----------------|--------|--------------------------------|
| device_id       | Long   | Primary Key                    |
| watch_mode_enum | String | TIME / WEATHER                 |

Репозиторий использует нативный запрос `INSERT ... ON CONFLICT ... DO UPDATE` для upsert-операции.

H2 Console доступен по: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:watchdb`
- Username: `sa`, Password: (пустой)

---

## Kafka

При каждом вызове `/api/watch/mode` отправляется событие в тему `watch-mode` (настраивается через `kafka.topic`).

**Формат события (JSON):**

```json
{
  "deviceId": 1,
  "mode": "WEATHER"
}
```

---

## Запуск

```bash
mvn spring-boot:run
```

Сервер запустится на: **http://localhost:8080**

---

## API Endpoints

### 1. Выбрать режим

```
PUT /api/watch/mode?deviceId=1&mode=TIME
PUT /api/watch/mode?deviceId=1&mode=WEATHER
```

**Параметры:**

| Параметр | Тип    | Описание              |
|----------|--------|-----------------------|
| deviceId | Long   | ID устройства         |
| mode     | String | Режим: TIME или WEATHER |

**Ответ:**
```
TIME
```

### 2. Показать

```
GET /api/watch/show?deviceId=1
```

**Параметры:**

| Параметр | Тип    | Описание              | По умолчанию |
|----------|--------|-----------------------|--------------|
| deviceId | Long   | ID устройства         | 1            |

**Ответ для режима TIME:**
```
Время: 14:30:45
```

**Ответ для режима WEATHER:**
```
Погода: +20°C, облачно
```

---

## Пример использования

```bash
# Устанавливаем режим "Погода"
curl -X PUT "http://localhost:8080/api/watch/mode?deviceId=1&mode=WEATHER"

# Показываем результат
curl "http://localhost:8080/api/watch/show?deviceId=1"
# Ответ: Погода: +20°C, облачно

# Переключаем режим на "Время"
curl -X PUT "http://localhost:8080/api/watch/mode?deviceId=1&mode=TIME"

# Показываем результат
curl "http://localhost:8080/api/watch/show?deviceId=1"
# Ответ: Время: 14:30:45
```
