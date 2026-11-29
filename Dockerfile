# Build the Angular frontend.
FROM node:22-alpine AS frontend-build
WORKDIR /workspace/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build -- --configuration production

# Package the Angular output into Spring Boot's static resource directory.
FROM maven:3.9.11-eclipse-temurin-17-alpine AS backend-build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
RUN mvn -f backend/pom.xml -B dependency:go-offline
COPY backend/src backend/src
COPY --from=frontend-build /workspace/frontend/dist/frontend/browser/ backend/src/main/resources/static/
RUN mvn -f backend/pom.xml -B -DskipTests package

# Small runtime image; Render supplies PORT at runtime.
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app
RUN addgroup -S easyroute && adduser -S easyroute -G easyroute
COPY --from=backend-build /workspace/backend/target/chapathi-order-delivery-api-0.0.1-SNAPSHOT.jar /app/app.jar
USER easyroute
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "/app/app.jar"]
