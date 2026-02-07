
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine


WORKDIR /app

COPY --from=build /app/target/*.jar client-service.jar

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-Xms256m -Xmx512m"

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar client-service.jar"]


# 1. Сборка образа:
#    docker build -t client-service:1.0.0 .
#
#    docker run -p 8080:8080 \
#      -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/client_db \
#      -e SPRING_DATASOURCE_USERNAME=postgres \
#      -e SPRING_DATASOURCE_PASSWORD=postgres \
#      -e SPRING_REDIS_HOST=redis \
#      -e SPRING_REDIS_PORT=6379 \
#      client-service:1.0.0

#    curl http://localhost:8080/actuator/health
