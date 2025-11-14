FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY ../pom.xml .
COPY ../common ./common
COPY ../ingest-service ./ingest-service
COPY ../validation-service ./validation-service
COPY ../transform-service ./transform-service
COPY ../dispatch-service ./dispatch-service
COPY ../ack-service ./ack-service
COPY ../reconcile-service ./reconcile-service
COPY ../admin-service ./admin-service
COPY ../audit-service ./audit-service
COPY ../observability-service ./observability-service
COPY . ./monolith-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/monolith-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

