FROM maven:3.9-eclipse-temurin-17

RUN curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt-get install -y nodejs

WORKDIR /app

# Frontend (caminho corrigido)
COPY patrulha-atena-v2/patrulha-atena-app-main/package*.json ./frontend/
RUN cd frontend && npm install

COPY patrulha-atena-v2/patrulha-atena-app-main/ ./frontend/
RUN cd frontend && npm run build

# Backend (caminho corrigido)
COPY patrulha-atena-v2/geo-ref-api-main/pom.xml ./backend/
COPY patrulha-atena-v2/geo-ref-api-main/src ./backend/src

RUN mkdir -p backend/src/main/resources/static
RUN cp -r frontend/dist/* backend/src/main/resources/static/

# Build e execução do Spring Boot (mantenha o final que já está no seu Dockerfile)
RUN cd backend && mvn clean package -DskipTests
EXPOSE 8080
CMD ["java", "-jar", "backend/target/*.jar"]
