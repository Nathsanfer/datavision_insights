# Etapa 1: Build da aplicação com Maven e Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia o pom.xml primeiro para aproveitar o cache de dependências
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e gera o .jar sem rodar testes no build
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: Imagem final leve apenas com JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

# Render define a variável PORT e o plano gratuito tem 512 MB de RAM; limitamos a heap da JVM para evitar OOM
ENTRYPOINT ["sh", "-c", "java -Xmx256m -Xms128m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -Dserver.port=${PORT:-8081} -jar app.jar"]
