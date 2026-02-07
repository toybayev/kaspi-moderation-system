#!/bin/bash

# ==========================================
# Скрипт управления системой модерации
# ==========================================

# Цвета
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

show_help() {
    echo "🎯 Система модерации обращений клиентов - Управление"
    echo ""
    echo "Использование: ./manage.sh [команда]"
    echo ""
    echo "Команды:"
    echo "  start             Запустить всю систему"
    echo "  stop              Остановить всю систему"
    echo "  restart           Перезапустить всю систему"
    echo "  status            Показать статус всех сервисов"
    echo "  logs [service]    Показать логи (всех или конкретного сервиса)"
    echo "  build             Пересобрать все Docker образы"
    echo "  clean             Остановить и удалить все данные (volumes)"
    echo "  test              Запустить тесты системы"
    echo "  help              Показать эту справку"
    echo ""
    echo "Примеры:"
    echo "  ./manage.sh start"
    echo "  ./manage.sh logs moderation-service"
    echo "  ./manage.sh restart"
}

start_system() {
    echo -e "${BLUE}🚀 Запуск системы модерации...${NC}"
    echo ""
    
    echo "1️⃣ Запуск инфраструктуры (Zookeeper, Kafka, PostgreSQL, Redis)..."
    docker-compose up -d zookeeper kafka postgres redis
    
    echo -e "${YELLOW}⏳ Ожидание готовности инфраструктуры (30 сек)...${NC}"
    sleep 30
    
    echo ""
    echo "2️⃣ Запуск микросервисов..."
    docker-compose up -d client-service enrichment-service moderation-service appeal-handler appeal-producer
    
    echo ""
    echo -e "${GREEN}✓ Система запущена!${NC}"
    echo ""
    echo "Проверьте статус командой: ./manage.sh status"
}

stop_system() {
    echo -e "${YELLOW}🛑 Остановка системы...${NC}"
    docker-compose down
    echo -e "${GREEN}✓ Система остановлена${NC}"
}

restart_system() {
    echo -e "${YELLOW}🔄 Перезапуск системы...${NC}"
    stop_system
    sleep 3
    start_system
}

show_status() {
    echo -e "${BLUE}📊 Статус системы${NC}"
    echo "=================="
    docker-compose ps
    echo ""
    
    echo -e "${BLUE}🔍 Health checks:${NC}"
    echo ""
    
    # Kafka
    if docker-compose exec kafka kafka-broker-api-versions --bootstrap-server localhost:9092 &>/dev/null; then
        echo -e "${GREEN}✓ Kafka работает${NC}"
    else
        echo -e "${RED}✗ Kafka не работает${NC}"
    fi
    
    # PostgreSQL
    if docker-compose exec postgres pg_isready -U postgres &>/dev/null; then
        echo -e "${GREEN}✓ PostgreSQL работает${NC}"
    else
        echo -e "${RED}✗ PostgreSQL не работает${NC}"
    fi
    
    # Redis
    if docker-compose exec redis redis-cli ping &>/dev/null | grep -q "PONG"; then
        echo -e "${GREEN}✓ Redis работает${NC}"
    else
        echo -e "${RED}✗ Redis не работает${NC}"
    fi
}

show_logs() {
    if [ -z "$1" ]; then
        echo -e "${BLUE}📋 Логи всех сервисов:${NC}"
        docker-compose logs -f
    else
        echo -e "${BLUE}📋 Логи сервиса: $1${NC}"
        docker-compose logs -f "$1"
    fi
}

build_services() {
    echo -e "${BLUE}🔨 Сборка Docker образов...${NC}"
    docker-compose build
    echo -e "${GREEN}✓ Сборка завершена${NC}"
}

clean_system() {
    echo -e "${RED}⚠️  ВНИМАНИЕ: Это удалит все данные (volumes)!${NC}"
    read -p "Вы уверены? (y/n) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo -e "${YELLOW}🧹 Очистка системы...${NC}"
        docker-compose down -v
        echo -e "${GREEN}✓ Система очищена${NC}"
    else
        echo "Отменено"
    fi
}

run_tests() {
    echo -e "${BLUE}🧪 Запуск тестов системы...${NC}"
    if [ -f "./test-system.sh" ]; then
        chmod +x ./test-system.sh
        ./test-system.sh
    else
        echo -e "${RED}✗ Файл test-system.sh не найден${NC}"
    fi
}

# Основная логика
case "$1" in
    start)
        start_system
        ;;
    stop)
        stop_system
        ;;
    restart)
        restart_system
        ;;
    status)
        show_status
        ;;
    logs)
        show_logs "$2"
        ;;
    build)
        build_services
        ;;
    clean)
        clean_system
        ;;
    test)
        run_tests
        ;;
    help|--help|-h|"")
        show_help
        ;;
    *)
        echo -e "${RED}Неизвестная команда: $1${NC}"
        echo ""
        show_help
        exit 1
        ;;
esac
