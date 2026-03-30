# ── Stage 1: Build ────────────────────────────────────────────────────────────
# Usa Maven para compilar e empacotar a aplicação
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copia o pom.xml primeiro para aproveitar o cache do Docker
# (as dependências só são baixadas novamente se o pom.xml mudar)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e compila
COPY src ./src
RUN mvn package -DskipTests -B

# ── Stage 2: Runtime ───────────────────────────────────────────────────────────
# Imagem menor, só com o JRE para rodar o jar
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copia o jar gerado pelo stage de build
COPY --from=build /app/target/*.jar app.jar

# Porta que o Spring vai escutar
EXPOSE 8080

# Comando de inicialização
ENTRYPOINT ["java", "-jar", "app.jar"]
