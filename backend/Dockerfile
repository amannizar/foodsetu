# FoodSetu backend — multi-stage Docker build for Render
# Stage 1: build the jar with Maven + JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Stage 2: small runtime image with only the JRE and the jar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/foodsetu-backend-1.0.0.jar app.jar
# Render free tier has 512 MB RAM — cap the JVM heap so it does not OOM
ENV JAVA_TOOL_OPTIONS="-Xmx384m -Xms128m"
# App times are India local time; without this the container runs in UTC
# and listing countdowns look expired to Indian users.
ENV TZ=Asia/Kolkata
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
