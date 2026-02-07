
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests


FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="kaspi-lab-student"
LABEL description="Appeal Producer - Сервис создания обращений и публикации в Kafka"
LABEL version="1.0.0"

WORKDIR /app

COPY --from=build /app/target/*.jar appeal-producer.jar

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

EXPOSE 8081

ENV JAVA_OPTS="-Xms256m -Xmx512m"

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar appeal-producer.jar"]


# 3. Проверка:
#    curl http://localhost:8081/actuator/health
#    curl -X POST http://localhost:8081/api/appeals \
#      -H "Content-Type: application/json" \
#      -d '{"clientId":"C001","category":"BILLING","description":"Test appeal message"}'
#
# ==========================================
