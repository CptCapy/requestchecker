# Build the executable application with the current Java LTS release.
FROM gradle:9.9.4-jdk25-alpine AS build
WORKDIR /workspace
COPY build.gradle settings.gradle gradle.properties ./
COPY src ./src
RUN gradle --no-daemon clean bootJar

# Run as an unprivileged user in a minimal JRE image.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/build/libs/requestchecker-1.0.0.jar app.jar
USER spring:spring
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
