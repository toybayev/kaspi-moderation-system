
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="kaspi-lab-student"
LABEL description="Enrichment Service - Обогащение данных клиентов из Redis кэша"
LABEL version="1.0.0"

WORKDIR /app

COPY --from=build /app/target/*.jar enrichment-service.jar

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Expose порт
EXPOSE 8082

ENV JAVA_OPTS="-Xms256m -Xmx512m"

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8082/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar enrichment-service.jar"]

# ==========================================
# КАК СОБРАТЬ И ЗАПУСТИТЬ
# ==========================================
#
# 1. Сборка образа:
#    docker build -t enrichment-service:1.0.0 .
#
# 2. Запуск контейнера:
#    docker run -p 8082:8082 \
#      -e REDIS_HOST=redis \
#      -e REDIS_PORT=6379 \
#      enrichment-service:1.0.0
#
# 3. Проверка:
#    curl http://localhost:8082/actuator/health
#    curl http://localhost:8082/api/enrichment/C001
#
# ==========================================
