# Live Coding Template

Spring Boot шаблон для прохождения лайв кодинга на собеседовании в Сбер.

## Package

`ru.vnook_dedoolee`

## Стек

- **Spring Boot 3.2.3**
- **Spring Web** — REST API
- **Spring Data JPA** — работа с БД
- **Spring Kafka** — работа с Kafka
- **Lombok** — уменьшение boilerplate кода
- **H2 Database** — встроенная БД для разработки

## Структура

```
src/main/java/ru/vnook_dedoolee/
├── LiveCodingApplication.java    — точка входа
├── DataInitializer.java          — начальная инициализация данных
├── controller/
│   └── TaskController.java       — REST контроллер
├── model/
│   └── Task.java                 — JPA сущность
├── repository/
│   └── TaskRepository.java       — репозиторий
├── service/
│   └── TaskService.java          — сервисный слой
├── producer/
│   └── TaskProducer.java         — Kafka producer
└── consumer/
    └── TaskConsumer.java         — Kafka consumer
```

## Запуск

```bash
mvn spring-boot:run
```

## API Endpoints

| Method | Path                       | Description           |
|--------|----------------------------|-----------------------|
| GET    | /api/tasks                 | Получить все задачи   |
| GET    | /api/tasks/{id}            | Получить задачу по ID |
| POST   | /api/tasks                 | Создать задачу        |
| PUT    | /api/tasks/{id}            | Обновить задачу       |
| DELETE | /api/tasks/{id}            | Удалить задачу        |
| GET    | /api/tasks/status/{status} | Фильтр по статусу     |

## H2 Console

Доступно по адресу: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:interviewsdb`
- Username: `sa`
- Password: (пустой)
