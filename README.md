# 🏗️ Kaspi Lab - Система модерации обращений клиентов

Микросервисная система для модерации обращений клиентов на базе событийной архитектуры с использованием Apache Kafka.

## 📋 Описание

Система принимает события об обращениях клиентов, обогащает данные через внешний сервис и принимает решение о дальнейшем прохождении обращения на основе бизнес-правил.

**Производительность:** 100 RPS

## 🏛️ Архитектура

### Микросервисы:
1. **Client-Service** (8080) - Управление клиентами
2. **Appeal-Producer** (8081) - Создание обращений
3. **Enrichment-Service** (8082) - Service-2 (обогащение данных из Redis)
4. **Moderation-Service** (8083) - Service-1 (модерация по правилам)
5. **Appeal-Handler** (8084) - Обработка одобренных обращений

### Инфраструктура:
- **Kafka** (9092) - Брокер сообщений
- **Zookeeper** (2181) - Координатор Kafka
- **PostgreSQL** (5432) - Реляционная БД (3 базы)
- **Redis** (6379) - Кэш для обогащения данных

## 🚀 Быстрый старт

### Предварительные требования:
- Docker 20.10+
- Docker Compose 2.0+
- Java 17+
- Maven 3.8+

### 1. Клонирование и подготовка

```bash
git clone <repository>
cd kaspi-moderation-system
```

### 2. Запуск инфраструктуры

```bash
# Запуск всей инфраструктуры
docker-compose up -d zookeeper kafka postgres redis

# Проверка статуса
docker-compose ps

# Просмотр логов
docker-compose logs -f
```

### 3. Ожидание готовности

Подождите ~30 секунд пока все сервисы запустятся и пройдут healthcheck.

**Проверка Kafka:**
```bash
docker-compose exec kafka kafka-topics --list --bootstrap-server localhost:9092
```

**Проверка PostgreSQL:**
```bash
docker-compose exec postgres psql -U postgres -c "\l"
```

**Проверка Redis:**
```bash
docker-compose exec redis redis-cli ping
# Ожидается: PONG
```

### 4. Сборка и запуск сервисов

После того как напишем код для каждого сервиса:

```bash
# Сборка всех сервисов
docker-compose build

# Запуск всех сервисов
docker-compose up -d

# ИЛИ запуск по отдельности
docker-compose up -d client-service
docker-compose up -d enrichment-service
docker-compose up -d moderation-service
docker-compose up -d appeal-handler
docker-compose up -d appeal-producer
```

## 📊 Проверка работы системы

### 1. Создание клиента

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "C123",
    "name": "Иван Иванов",
    "email": "ivan@example.com",
    "phone": "+77001234567",
    "vipStatus": true,
    "riskLevel": "low"
  }'
```

### 2. Проверка обогащения данных

```bash
curl http://localhost:8082/api/enrich/C123
```

### 3. Создание обращения

```bash
curl -X POST http://localhost:8081/api/appeals \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "C123",
    "category": "TECHNICAL_SUPPORT",
    "subject": "Не работает приложение",
    "description": "После обновления приложение вылетает",
    "priority": "HIGH"
  }'
```

### 4. Просмотр событий в Kafka

**Topic-1 (входящие обращения):**
```bash
docker-compose exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic incoming-appeals \
  --from-beginning
```

**Topic-2 (одобренные обращения):**
```bash
docker-compose exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic approved-appeals \
  --from-beginning
```

### 5. Проверка данных в PostgreSQL

**Обработанные события:**
```bash
docker-compose exec postgres psql -U postgres -d moderation_db \
  -c "SELECT * FROM processed_events ORDER BY processed_at DESC LIMIT 5;"
```

**Активные обращения:**
```bash
docker-compose exec postgres psql -U postgres -d moderation_db \
  -c "SELECT * FROM active_appeals WHERE status = 'ACTIVE';"
```

**Одобренные обращения:**
```bash
docker-compose exec postgres psql -U postgres -d appeals_db \
  -c "SELECT * FROM approved_appeals ORDER BY approved_at DESC LIMIT 5;"
```

### 6. Проверка Redis

```bash
# Подключение к Redis CLI
docker-compose exec redis redis-cli

# Получение списка ключей
KEYS client:*

# Получение данных клиента
GET client:C123

# Выход
exit
```

## 🎯 Бизнес-правила модерации

### Правило 1: Наличие активных обращений
Если у клиента уже есть активное обращение по той же категории → REJECTED

### Правило 2: Идемпотентность
Если событие с таким event_id уже обработано → DUPLICATE

### Правило 3: Рабочее время
Категории BILLING, COMPLAINT, ACCOUNT работают только 09:00-18:00 → REJECTED

## 📂 Структура проекта

```
kaspi-moderation-system/
├── docker-compose.yml          # Инфраструктура
├── .env                        # Переменные окружения
├── init-scripts/               # SQL скрипты для PostgreSQL
│   └── 01-init-databases.sql
├── client-service/             # Сервис управления клиентами
├── appeal-producer/            # Генератор обращений
├── enrichment-service/         # Service-2 (обогащение)
├── moderation-service/         # Service-1 (модерация)
└── appeal-handler/             # Обработчик Topic-2
```

## 🛠️ Команды для разработки

### Остановка всех сервисов
```bash
docker-compose down
```

### Остановка с удалением volumes
```bash
docker-compose down -v
```

### Пересборка конкретного сервиса
```bash
docker-compose build moderation-service
docker-compose up -d moderation-service
```

### Просмотр логов конкретного сервиса
```bash
docker-compose logs -f moderation-service
```

### Рестарт конкретного сервиса
```bash
docker-compose restart moderation-service
```

## 🧪 Тестовые данные

В базе данных автоматически создаются тестовые клиенты:

| client_id | name | vip_status | risk_level |
|-----------|------|------------|------------|
| C001 | Иван Иванов | true | low |
| C002 | Мария Петрова | false | low |
| C003 | Алексей Сидоров | false | medium |
| C004 | Анна Ковалева | true | low |
| C005 | Дмитрий Смирнов | false | high |

## 📈 Мониторинг

### Health Checks

Все сервисы имеют health checks:
- **Zookeeper**: `nc -z localhost 2181`
- **Kafka**: `kafka-broker-api-versions --bootstrap-server localhost:9092`
- **PostgreSQL**: `pg_isready -U postgres`
- **Redis**: `redis-cli ping`

### Проверка статуса
```bash
docker-compose ps
```

## 🐛 Troubleshooting

### Kafka не запускается
```bash
# Очистка данных Kafka
docker-compose down -v
docker-compose up -d zookeeper kafka
```

### PostgreSQL ошибки подключения
```bash
# Проверка логов
docker-compose logs postgres

# Пересоздание контейнера
docker-compose down
docker-compose up -d postgres
```

### Redis недоступен
```bash
# Проверка
docker-compose exec redis redis-cli ping

# Рестарт
docker-compose restart redis
```

## 📚 Дополнительные ресурсы

- [ARCHITECTURE.md](./ARCHITECTURE.md) - Полная архитектура системы
- [Spring Kafka Documentation](https://spring.io/projects/spring-kafka)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)

## ✅ Чек-лист перед сдачей

- [ ] Все 5 сервисов запускаются без ошибок
- [ ] Kafka топики создаются автоматически
- [ ] PostgreSQL схемы инициализируются
- [ ] Redis хранит данные о клиентах
- [ ] Client-Service: CRUD работает
- [ ] Appeal-Producer: публикует в Topic-1
- [ ] Moderation-Service: проверяет все 3 правила
- [ ] Enrichment-Service: обогащает из Redis
- [ ] Appeal-Handler: сохраняет в appeals_db
- [ ] Retry-логика при ошибках Service-2
- [ ] Идемпотентность реализована
- [ ] Производительность: 100 RPS

## 👨‍💻 Автор

Kaspi Lab Practice Student  
practice@kaspi.kz

---

**Удачи с проектом! 🚀**
