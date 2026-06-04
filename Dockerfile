# ================================================================
# Dockerfile — Comanda Digital (Spring Boot)
# Multi-stage build: compila com Maven e roda com JRE mínimo
# ================================================================

# ── Estágio 1: BUILD ─────────────────────────────────────────────
# Usa a imagem oficial Maven com Java 17 para compilar o projeto
FROM maven:3.9.6-eclipse-temurin-17 AS build

# Define o diretório de trabalho dentro do container
WORKDIR /app

# Copia primeiro só o pom.xml para aproveitar o cache do Docker
# (se o código mudar mas o pom não, as dependências não são baixadas de novo)
COPY pom.xml .

# Baixa todas as dependências Maven (cacheia esta camada)
RUN mvn dependency:go-offline -B

# Copia o código fonte completo
COPY src ./src

# Compila e gera o JAR (pula os testes para agilizar o build)
RUN mvn clean package -DskipTests -B

# ── Estágio 2: RUNTIME ───────────────────────────────────────────
# Usa uma imagem JRE mínima (muito menor que o JDK completo)
FROM eclipse-temurin:17-jre-alpine

# Metadados da imagem
LABEL maintainer="Comanda Digital"
LABEL description="Sistema de Pedidos para Dark Kitchen"
LABEL version="1.0.0"

# Cria um usuário não-root por segurança (boa prática)
RUN addgroup -S spring && adduser -S spring -G spring

# Define o diretório de trabalho
WORKDIR /app

# Copia o JAR gerado no estágio de build
COPY --from=build /app/target/comanda-digital-1.0.0.jar app.jar

# Ajusta o dono do arquivo para o usuário não-root
RUN chown spring:spring app.jar

# Muda para o usuário não-root
USER spring

# Expõe a porta do Spring Boot
EXPOSE 8080

# Variáveis de ambiente com valores padrão (sobrescritas pelo docker-compose)
ENV SPRING_PROFILES_ACTIVE=docker
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Comando de inicialização
# O $JAVA_OPTS permite ajustar memória sem rebuildar a imagem
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
