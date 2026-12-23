# Медиапортал

REST API для статей, видео и подкастов.

## Запуск

Нужны Docker и Docker Compose. Команда запуска из папки проекта

```sh
docker compose up --build -d
```

- API — [localhost:8080/api/articles](http://localhost:8080/api/articles)
- Swagger UI — [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI — [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Для остановки выполните `docker compose down`. Данные сохраняются в томе PostgreSQL.

Пароль в Compose предназначен для локального запуска. Его можно задать переменной `POSTGRES_PASSWORD` в `.env` перед первым запуском.

## Демонстрация

Импортируйте [коллекцию Postman](media-portal.postman_collection.json) и откройте папку **Подкасты**.

1. **Создать** — добавить подкаст с одним эпизодом. ID сохранится в коллекции.
2. **Обновить** → **Получить по ID** — проверить, что эпизодов стало два.
3. **Удалить** → **Получить по ID** — проверить ответ `404`.

## Тесты

Нужны Java 17, Maven и запущенный Docker. Из папки проекта выполните `mvn test`. Интеграционные тесты поднимут отдельную PostgreSQL.
