# =========================
# Frontend build stage
# =========================
FROM node:20-alpine AS frontend-build
WORKDIR /frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend .
RUN npm run build


# =========================
# Backend build stage
# =========================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY backend/pom.xml .

RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -DskipTests

COPY backend/src ./src

# Copy frontend dist into Spring Boot static folder
COPY --from=frontend-build /frontend/dist ./src/main/resources/static

RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests

RUN mkdir -p target/dependency \
 && (cd target/dependency; jar -xf ../*.jar)


# =========================
# Runtime stage
# =========================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/dependency/BOOT-INF/lib ./lib
COPY --from=build /app/target/dependency/META-INF ./META-INF
COPY --from=build /app/target/dependency/BOOT-INF/classes ./

EXPOSE 8000

ENTRYPOINT ["java", "-cp", ".:lib/*", "com.example.backend.BackendApplication"]
