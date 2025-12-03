FROM eclipse-temurin:17-jdk AS builder

WORKDIR /build

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src ./src

RUN chmod +x mvnw
RUN ./mvnw package -DskipTests


FROM eclipse-temurin:17-jdk
WORKDIR /app

COPY --from=builder /build/target/client_service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
