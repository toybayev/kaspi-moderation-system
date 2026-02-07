#!/bin/bash

# ==========================================
# Скрипт тестирования системы модерации
# ==========================================

echo "🚀 Тестирование системы модерации обращений клиентов"
echo "=================================================="

# Цвета для вывода
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Базовые URL
CLIENT_SERVICE="http://localhost:8080"
APPEAL_PRODUCER="http://localhost:8081"
ENRICHMENT_SERVICE="http://localhost:8082"

echo ""
echo "📋 Шаг 1: Проверка доступности сервисов"
echo "----------------------------------------"

# Проверка Client-Service
if curl -s -o /dev/null -w "%{http_code}" $CLIENT_SERVICE/actuator/health | grep -q "200"; then
    echo -e "${GREEN}✓ Client-Service доступен${NC}"
else
    echo -e "${RED}✗ Client-Service недоступен${NC}"
fi

# Проверка Appeal-Producer
if curl -s -o /dev/null -w "%{http_code}" $APPEAL_PRODUCER/actuator/health | grep -q "200"; then
    echo -e "${GREEN}✓ Appeal-Producer доступен${NC}"
else
    echo -e "${RED}✗ Appeal-Producer недоступен${NC}"
fi

# Проверка Enrichment-Service
if curl -s -o /dev/null -w "%{http_code}" $ENRICHMENT_SERVICE/actuator/health | grep -q "200"; then
    echo -e "${GREEN}✓ Enrichment-Service доступен${NC}"
else
    echo -e "${RED}✗ Enrichment-Service недоступен${NC}"
fi

echo ""
echo "👤 Шаг 2: Создание тестового клиента"
echo "----------------------------------------"

CLIENT_RESPONSE=$(curl -s -X POST $CLIENT_SERVICE/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "C999",
    "name": "Тестовый Клиент",
    "email": "test@example.com",
    "phone": "+77009999999",
    "vipStatus": true,
    "riskLevel": "low"
  }')

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Клиент успешно создан${NC}"
    echo "Ответ: $CLIENT_RESPONSE"
else
    echo -e "${RED}✗ Ошибка при создании клиента${NC}"
fi

sleep 2

echo ""
echo "🔍 Шаг 3: Проверка обогащения данных"
echo "----------------------------------------"

ENRICH_RESPONSE=$(curl -s $ENRICHMENT_SERVICE/api/enrich/C999)

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Данные успешно обогащены${NC}"
    echo "Ответ: $ENRICH_RESPONSE"
else
    echo -e "${RED}✗ Ошибка при обогащении данных${NC}"
fi

sleep 2

echo ""
echo "📨 Шаг 4: Создание обращения (должно быть одобрено)"
echo "----------------------------------------"

APPEAL_RESPONSE=$(curl -s -X POST $APPEAL_PRODUCER/api/appeals \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "C999",
    "category": "TECHNICAL_SUPPORT",
    "subject": "Тестовое обращение",
    "description": "Это тестовое обращение для проверки системы",
    "priority": "HIGH"
  }')

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Обращение успешно создано${NC}"
    echo "Ответ: $APPEAL_RESPONSE"
else
    echo -e "${RED}✗ Ошибка при создании обращения${NC}"
fi

sleep 5

echo ""
echo "📊 Шаг 5: Проверка данных в PostgreSQL"
echo "----------------------------------------"

echo "Обработанные события:"
docker-compose exec -T postgres psql -U postgres -d moderation_db \
  -c "SELECT event_id, client_id, category, status FROM processed_events WHERE client_id = 'C999' ORDER BY processed_at DESC LIMIT 3;"

echo ""
echo "Активные обращения:"
docker-compose exec -T postgres psql -U postgres -d moderation_db \
  -c "SELECT appeal_id, client_id, category, status FROM active_appeals WHERE client_id = 'C999' AND status = 'ACTIVE';"

echo ""
echo "Одобренные обращения:"
docker-compose exec -T postgres psql -U postgres -d appeals_db \
  -c "SELECT appeal_id, client_id, category, client_name, vip_status FROM approved_appeals WHERE client_id = 'C999' ORDER BY approved_at DESC LIMIT 3;"

echo ""
echo "📨 Шаг 6: Тест правила 1 - Активное обращение (должно быть отклонено)"
echo "----------------------------------------"

APPEAL_DUPLICATE=$(curl -s -X POST $APPEAL_PRODUCER/api/appeals \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "C999",
    "category": "TECHNICAL_SUPPORT",
    "subject": "Повторное обращение",
    "description": "Это должно быть отклонено",
    "priority": "HIGH"
  }')

echo "Ответ: $APPEAL_DUPLICATE"
sleep 3

echo ""
echo "🕐 Шаг 7: Тест правила 3 - Рабочее время (BILLING вне времени)"
echo "----------------------------------------"

CURRENT_HOUR=$(date +%H)
if [ $CURRENT_HOUR -lt 9 ] || [ $CURRENT_HOUR -ge 18 ]; then
    echo -e "${YELLOW}⚠ Сейчас вне рабочего времени, обращение должно быть отклонено${NC}"
    
    APPEAL_BILLING=$(curl -s -X POST $APPEAL_PRODUCER/api/appeals \
      -H "Content-Type: application/json" \
      -d '{
        "clientId": "C999",
        "category": "BILLING",
        "subject": "Вопрос по оплате",
        "description": "Это должно быть отклонено вне рабочего времени",
        "priority": "MEDIUM"
      }')
    
    echo "Ответ: $APPEAL_BILLING"
else
    echo -e "${YELLOW}⚠ Сейчас рабочее время, пропускаем тест${NC}"
fi

sleep 3

echo ""
echo "📈 Шаг 8: Проверка Kafka топиков"
echo "----------------------------------------"

echo "Сообщения в Topic-1 (последние 3):"
docker-compose exec -T kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic incoming-appeals \
  --from-beginning \
  --max-messages 3 \
  --timeout-ms 5000 2>/dev/null || echo "Нет сообщений"

echo ""
echo "Сообщения в Topic-2 (последние 3):"
docker-compose exec -T kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic approved-appeals \
  --from-beginning \
  --max-messages 3 \
  --timeout-ms 5000 2>/dev/null || echo "Нет сообщений"

echo ""
echo "=================================================="
echo -e "${GREEN}✓ Тестирование завершено!${NC}"
echo "=================================================="
