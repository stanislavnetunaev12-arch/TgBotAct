# Deploy

## Локальный запуск

1. Скопируй `.env.example` в `.env`.
2. Вставь токен Telegram-бота в `TELEGRAM_BOT_TOKEN`.
3. Для локальной БД оставь:
   `DATABASE_URL=jdbc:sqlite:data/bot_new.db`
4. Запусти:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

Для тестов:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1 test
```

## Railway + MySQL

Проект готов к деплою в Railway через `Dockerfile`.

1. Подключи репозиторий к Railway.
2. Убедись, что в проекте уже есть MySQL service.
3. В Java-сервисе добавь:
   `TELEGRAM_BOT_TOKEN=<твой токен>`
4. Переменную `DATABASE_URL` можно не добавлять, потому что код умеет читать Railway-переменные `MYSQL_URL` и `MYSQL_PUBLIC_URL` напрямую.
5. Если хочешь задать её явно, используй:
   `DATABASE_URL=${{MYSQL_URL}}`

Для Railway лучше использовать внутренний `MYSQL_URL`, а не публичный `MYSQL_PUBLIC_URL`.

## Что хранится в БД

- профиль пользователя
- текущий индекс вопроса
- число правильных и всех ответов
- список уже пройденных вопросов

## Безопасность

- `.env` не коммитится в Git
- токен Telegram и пароли БД лучше перевыпустить, если они уже были показаны публично
