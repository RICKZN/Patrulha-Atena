
FROM node:20-slim AS frontend
WORKDIR /app/frontend

COPY patrulha-atena-v2/patrulha-atena-app-main/package*.json ./
RUN npm install

COPY patrulha-atena-v2/patrulha-atena-app-main/ ./
RUN npm run build

# Etapa 2: Build do Backend (já vem com Maven e Java 17 instalados)
FROM maven:3.9-eclipse-temurin-17
WORKDIR /app

COPY patrulha-atena-v2/geo-ref-api-main/pom.xml ./backend/
COPY patrulha-atena-v2/geo-ref-api-main/src ./backend/src

RUN mkdir -p backend/src/main/resources/static
COPY --from=frontend /app/frontend/dist/ ./backend/src/main/resources/static/

RUN cd backend && mvn clean package -DskipTests
EXPOSE 8080
CMD ["sh", "-c", "java -jar backend/target/*.jar"]
