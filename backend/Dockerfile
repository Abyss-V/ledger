# Build stage
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline

COPY src ./src

RUN ./mvnw clean package -DskipTests


# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

RUN groupadd --system ledgerflow && \
    useradd --system --gid ledgerflow ledgerflow

USER ledgerflow

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]