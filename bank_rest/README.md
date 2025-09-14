# Bank Cards Management System

REST API для управления банковскими картами с JWT аутентификацией и ролевым доступом.

## 🚀 Запуск приложения

### Docker (рекомендуется)

1. Клонировать репозиторий
2. Перейти в директорию проекта
3. Запустить Docker Compose:
```bash
docker-compose up --build
```

Приложение будет доступно по адресу: http://localhost:8080

### Локальный запуск

#### Требования
- Java 17+
- PostgreSQL 15+
- Maven 3.6+

#### Настройка базы данных
```sql
CREATE DATABASE bankdb;
CREATE USER bankuser WITH PASSWORD 'bankpass';
GRANT ALL PRIVILEGES ON DATABASE bankdb TO bankuser;
```

#### Запуск
```bash
./mvnw spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8081

## 📚 API Документация

- Swagger UI: http://localhost:8080/swagger-ui.html (Docker) или http://localhost:8081/swagger-ui.html (локально)
- OpenAPI спецификация: `docs/openapi.yaml`

## 🔐 Аутентификация

### Тестовые пользователи
После запуска автоматически создаются:

**Администратор:**
- Username: `admin`
- Password: `admin123`
- Роль: ADMIN

**Пользователь:**
- Username: `user`
- Password: `user123`
- Роль: USER

### Получение JWT токена
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### Использование токена
```bash
curl -X GET http://localhost:8080/api/admin/cards \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🧪 Тестирование

Запуск юнит-тестов:
```bash
./mvnw test
```

## 🏗️ Архитектура

- **Spring Boot 3** - основной фреймворк
- **Spring Security + JWT** - аутентификация и авторизация
- **Spring Data JPA** - работа с базой данных
- **PostgreSQL** - база данных
- **Liquibase** - миграции БД
- **AES шифрование** - защита номеров карт
- **Swagger/OpenAPI** - документация API

## 📋 Основные эндпоинты

### Аутентификация
- `POST /api/auth/login` - вход в систему
- `POST /api/auth/register` - регистрация

### Пользователь
- `GET /api/user/cards` - просмотр своих карт
- `POST /api/user/cards/transfer` - перевод между картами
- `GET /api/user/cards/{id}/balance` - баланс карты
- `PUT /api/user/cards/{id}/block` - блокировка карты

### Администратор
- `GET /api/admin/cards` - все карты
- `POST /api/admin/cards` - создание карты
- `DELETE /api/admin/cards/{id}` - удаление карты
- `GET /api/admin/users` - все пользователи