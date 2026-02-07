
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests


FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="kaspi-lab-student"
LABEL description="Moderation Service - Гибридный реактивный сервис модерации (Reactor Kafka + WebClient + JPA)"
LABEL version="1.0.0"

WORKDIR /app

COPY --from=build /app/target/*.jar moderation-service.jar

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

EXPOSE 8083

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8083/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar moderation-service.jar"]


# 2. Запуск контейнера:
#    docker run -p 8083:8083 \
#      -e DB_HOST=postgres \
#      -e DB_PORT=5432 \
#      -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
#      -e ENRICHMENT_SERVICE_URL=http://enrichment-service:8082 \
#      moderation-service:1.0.0
