FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

FROM eclipse-temurin:21-jre AS layers
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:21-jre
WORKDIR /app

# Dépendances Maven — change rarement, cache stable
COPY --from=layers /app/dependencies/ ./

# Loader Spring Boot — change peu
COPY --from=layers /app/spring-boot-loader/ ./

# Tes dépendances SNAPSHOT
COPY --from=layers /app/snapshot-dependencies/ ./

# Ton code — rebuild fréquent
COPY --from=layers /app/application/ ./

EXPOSE 8080

# ← le JarLauncher est une classe Java, pas un exécutable système
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]