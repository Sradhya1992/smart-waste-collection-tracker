FROM gradle:8.9-jdk17 AS build
ARG SERVICE_NAME
WORKDIR /app
COPY . .
RUN gradle :${SERVICE_NAME}:bootJar --no-daemon

FROM eclipse-temurin:17-jre
ARG SERVICE_NAME
WORKDIR /app
COPY --from=build /app/${SERVICE_NAME}/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
